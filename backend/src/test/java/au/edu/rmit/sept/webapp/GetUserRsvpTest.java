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
class GetUserRsvpTest {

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
        void shouldReturnUserRSVPsSuccessfully() throws Exception {
                // Insert test user
                String email = "rsvpuser" + System.currentTimeMillis() + "@example.com";
                jdbc.update("INSERT INTO Users (\"User_FirstName\", \"User_Surname\", \"User_Password\", \"User_Email\", \"User_Type\") VALUES (?, ?, ?, ?, ?)",
                                "RSVP", "Tester", "password", email, 0);
                int userId = jdbc.queryForObject("SELECT \"User_ID\" FROM Users WHERE \"User_Email\" = ?",
                                Integer.class, email);

                // Insert event
                String eventName = "RSVP Event " + System.currentTimeMillis();
                jdbc.update("INSERT INTO Events (\"Event_Name\", \"Event_StartDateTime\", \"Event_EndDateTime\", \"Event_OrganiserID\") VALUES (?, ?, ?, ?)",
                                eventName, 1700000000, 1700003600, userId);
                int eventId = jdbc.queryForObject("SELECT \"Event_ID\" FROM Events WHERE \"Event_Name\" = ?",
                                Integer.class, eventName);

                // Insert RSVP
                jdbc.update("INSERT INTO RSVPs (\"RSVP_Attendee\", \"RSVP_Event\") VALUES (?, ?)", userId, eventId);

                mockMvc.perform(get("/api/rsvp/user/" + userId))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.User_ID").value(userId))
                                .andExpect(jsonPath("$.RSVP_Event[0]").value(eventId));
        }

        @Test
        void shouldReturnEmptyArrayWhenUserHasNoRSVPs() throws Exception {
                // User exists but no RSVP
                String email = "norsvp" + System.currentTimeMillis() + "@example.com";
                jdbc.update("INSERT INTO Users (\"User_FirstName\", \"User_Surname\", \"User_Password\", \"User_Email\", \"User_Type\") VALUES (?, ?, ?, ?, ?)",
                                "No", "RSVP", "password", email, 0);
                int userId = jdbc.queryForObject("SELECT \"User_ID\" FROM Users WHERE \"User_Email\" = ?",
                                Integer.class, email);

                mockMvc.perform(get("/api/rsvp/user/" + userId))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.User_ID").value(userId))
                                .andExpect(jsonPath("$.RSVP_Event").isArray())
                                .andExpect(jsonPath("$.RSVP_Event").isEmpty());
        }

        @Test
        void shouldReturnEmptyArrayForNonExistentUser() throws Exception {
                int fakeUserId = 999999;
                mockMvc.perform(get("/api/rsvp/user/" + fakeUserId))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.User_ID").value(fakeUserId))
                                .andExpect(jsonPath("$.RSVP_Event").isArray())
                                .andExpect(jsonPath("$.RSVP_Event").isEmpty());
        }

}
