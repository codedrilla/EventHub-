package au.edu.rmit.sept.webapp;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class CheckRSVPTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbc;

    // positive test case
    @Test
    void shouldReturnTrue_whenUserHasRsvped() throws Exception {
        // insert user, event, and RSVP
        String uniqueEmail = "rsvpcheck" + System.currentTimeMillis() + "@example.com";
        jdbc.update(
                "INSERT INTO Users (User_FirstName, User_Surname, User_Password, User_Email, User_Type) VALUES (?, ?, ?, ?, ?)",
                "John", "Doe", "pass", uniqueEmail, "regular");

        Integer userId = jdbc.queryForObject("SELECT User_ID FROM Users WHERE User_Email = ?", Integer.class,
                uniqueEmail);

        String eventName = "RSVP Check Event " + System.currentTimeMillis();
        jdbc.update(
                "INSERT INTO Events (Event_Name, Event_StartDateTime, Event_EndDateTime, Event_Description, Event_OrganiserID, Event_Category, Event_Keywords, Event_Location, Event_Capacity) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
                eventName,
                System.currentTimeMillis() / 1000,
                System.currentTimeMillis() / 1000 + 3600,
                "Testing RSVP Check", userId, "Category", "Keyword", "Location", 20);

        Integer eventId = jdbc.queryForObject("SELECT Event_ID FROM Events WHERE Event_Name = ?", Integer.class,
                eventName);

        // Add RSVP
        jdbc.update(
                "INSERT INTO RSVPs (RSVP_Attendee, RSVP_Event) VALUES (?, ?)",
                userId, eventId);

        // Act & Assert — expect true
        mockMvc.perform(post("/api/rsvp/check")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"userID\": " + userId + ", \"eventID\": " + eventId + "}"))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));

        // Cleanup
        jdbc.update("DELETE FROM RSVPs WHERE RSVP_Attendee = ? AND RSVP_Event = ?", userId, eventId);
        jdbc.update("DELETE FROM Events WHERE Event_ID = ?", eventId);
        jdbc.update("DELETE FROM Users WHERE User_ID = ?", userId);
    }

    // negative test case
    @Test
    void shouldReturnFalse_whenUserHasNotRsvped() throws Exception {
        // Arrange — insert user and event but no RSVP
        String uniqueEmail = "notrsvp" + System.currentTimeMillis() + "@example.com";
        jdbc.update(
                "INSERT INTO Users (User_FirstName, User_Surname, User_Password, User_Email, User_Type) VALUES (?, ?, ?, ?, ?)",
                "Jane", "Smith", "pass", uniqueEmail, "regular");

        Integer userId = jdbc.queryForObject("SELECT User_ID FROM Users WHERE User_Email = ?", Integer.class,
                uniqueEmail);

        String eventName = "Not RSVPed Event " + System.currentTimeMillis();
        jdbc.update(
                "INSERT INTO Events (Event_Name, Event_StartDateTime, Event_EndDateTime, Event_Description, Event_OrganiserID, Event_Category, Event_Keywords, Event_Location, Event_Capacity) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
                eventName,
                System.currentTimeMillis() / 1000,
                System.currentTimeMillis() / 1000 + 3600,
                "No RSVP for this test", userId, "Category", "Keyword", "Location", 20);

        Integer eventId = jdbc.queryForObject("SELECT Event_ID FROM Events WHERE Event_Name = ?", Integer.class,
                eventName);

        // Act & Assert — expect false
        mockMvc.perform(post("/api/rsvp/check")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"userID\": " + userId + ", \"eventID\": " + eventId + "}"))
                .andExpect(status().isOk())
                .andExpect(content().string("false"));

        // Cleanup
        jdbc.update("DELETE FROM Events WHERE Event_ID = ?", eventId);
        jdbc.update("DELETE FROM Users WHERE User_ID = ?", userId);
    }

    // boundary test case
    @Test
    void shouldReturnFalse_whenIdsAreInvalidOrNegative() throws Exception {
        // invalid or negative IDs
        mockMvc.perform(post("/api/rsvp/check")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"userID\": -1, \"eventID\": -5}"))
                .andExpect(status().isOk())
                .andExpect(content().string("false"));

        // Zero values
        mockMvc.perform(post("/api/rsvp/check")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"userID\": 0, \"eventID\": 0}"))
                .andExpect(status().isOk())
                .andExpect(content().string("false"));

        // Very large IDs
        mockMvc.perform(post("/api/rsvp/check")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"userID\": 999999999, \"eventID\": 888888888}"))
                .andExpect(status().isOk())
                .andExpect(content().string("false"));
    }

}
