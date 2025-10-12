package au.edu.rmit.sept.webapp;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@Rollback
class EventRecommendationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbc;

    @BeforeEach
    void cleanTables() {
        jdbc.update("DELETE FROM RSVPs");
        jdbc.update("DELETE FROM Images");
        jdbc.update("DELETE FROM Events");
        jdbc.update("DELETE FROM Users");
    }

    @Test
    void shouldReturnRecommendationsBasedOnUserRSVPKeywords() throws Exception {
        // Insert user
        String email = "recotest" + System.currentTimeMillis() + "@example.com";
        jdbc.update(
                "INSERT INTO Users (\"User_FirstName\", \"User_Surname\", \"User_Password\", \"User_Email\", \"User_Type\") VALUES (?, ?, ?, ?, ?)",
                "Alice", "Smith", "pass123", email, 0);

        int userId = jdbc.queryForObject("SELECT \"User_ID\" FROM Users WHERE \"User_Email\" = ?", Integer.class,
                email);

        // Insert events with keywords
        jdbc.update(
                """
                            INSERT INTO Events ("Event_ID", "Event_Name", "Event_Keywords", "Event_StartDateTime", "Event_EndDateTime", "Event_OrganiserID")
                            VALUES (100, 'Music Fest', 'music,concert', 2000000000, 2000003600, ?)
                        """,
                userId);
        jdbc.update(
                """
                            INSERT INTO Events ("Event_ID", "Event_Name", "Event_Keywords", "Event_StartDateTime", "Event_EndDateTime", "Event_OrganiserID")
                            VALUES (101, 'Food Expo', 'food,market', 2000000000, 2000003600, ?)
                        """,
                userId);
        jdbc.update(
                """
                            INSERT INTO Events ("Event_ID", "Event_Name", "Event_Keywords", "Event_StartDateTime", "Event_EndDateTime", "Event_OrganiserID")
                            VALUES (102, 'Jazz Night', 'music,jazz', 2000000000, 2000003600, ?)
                        """,
                userId);

        // Simulate RSVP to one event (interested in "music")
        jdbc.update("""
                    INSERT INTO RSVPs ("RSVP_Event", "RSVP_Attendee")
                    VALUES (?, ?)
                """, 100, userId);

        // Now test recommendation endpoint
        mockMvc.perform(get("/api/event/recommendations")
                .param("id", String.valueOf(userId)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                // expect Jazz Night (has music keyword, not RSVP’d)
                .andExpect(jsonPath("$[0].Event_Name").value("Jazz Night"));
    }

    @Test
    void shouldReturnNoContentWhenUserHasNoRSVPs() throws Exception {
        // Insert user
        jdbc.update("""
                    INSERT INTO "Users" ("User_FirstName", "User_Surname", "User_Password", "User_Email", "User_Type")
                    VALUES (?, ?, ?, ?, ?)
                """, "Empty", "User", "nopass", "emptyuser@example.com", 0);
        int userId = jdbc.queryForObject("SELECT \"User_ID\" FROM \"Users\" WHERE \"User_Email\" = ?", Integer.class,
                "emptyuser@example.com");

        // Call recommendation API
        mockMvc.perform(get("/api/event/recommendations")
                .param("id", String.valueOf(userId)))
                .andExpect(status().isNoContent());
    }
}
