package au.edu.rmit.sept.webapp;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class RSVPEventTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JdbcTemplate jdbc;

    // @Test
    // void successfulRsvp() throws Exception {
    // // Insert test user
    // String uniqueEmail = "test" + System.currentTimeMillis() + "@example.com";
    // String uniqueUsername = "testuser" + System.currentTimeMillis();
    // jdbc.update(
    // "INSERT INTO Users (User_Username, User_FirstName, User_Surname,
    // User_Password, User_Email, User_Type) "
    // +
    // "VALUES (?, ?, ?, ?, ?, ?)",
    // uniqueUsername, "Test", "User", "password123", uniqueEmail, "regular");

    // Integer userId = jdbc.queryForObject(
    // "SELECT User_ID FROM Users WHERE User_Email = ?",
    // Integer.class, uniqueEmail);

    // // Insert test event
    // jdbc.update(
    // "INSERT INTO Events (Event_Name, Event_StartDateTime, Event_EndDateTime,
    // Event_Description, Event_OrganiserID, Event_Category, Event_Keywords,
    // Event_Location, Event_Capacity) "
    // +
    // "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
    // "Test Event", System.currentTimeMillis() / 1000,
    // System.currentTimeMillis() / 1000 + 3600,
    // "Desc", 1, "Category", "Keyword", "Location", 10);

    // Integer eventId = jdbc.queryForObject(
    // "SELECT Event_ID FROM Events WHERE Event_Name = ?",
    // Integer.class, "Test Event");

    // // Perform RSVP
    // mockMvc.perform(post("/api/rsvp/create")
    // .contentType(MediaType.APPLICATION_JSON)
    // .content("{\"eventID\":" + eventId + ",\"userID\":" + userId + "}"))
    // .andExpect(status().isCreated())
    // .andExpect(jsonPath("$.id").exists());
    // }

    @Test
    void successfulRsvp() throws Exception {
        // Insert test user
        String uniqueUsername = "testuser_" + System.currentTimeMillis();
        String uniqueEmail = "test" + System.currentTimeMillis() + "@example.com";

        jdbc.update(
                "INSERT INTO Users (User_Username, User_FirstName, User_Surname, User_Password, User_Email, User_Type) "
                        +
                        "VALUES (?, ?, ?, ?, ?, ?)",
                uniqueUsername, "Test", "User", "password123", uniqueEmail, "regular");

        // Get generated user ID
        Integer userId = jdbc.queryForObject(
                "SELECT User_ID FROM Users WHERE User_Username = ?",
                Integer.class,
                uniqueUsername);

        // Insert test event
        String uniqueEventName = "Test Event " + System.currentTimeMillis();
        jdbc.update(
                "INSERT INTO Events (Event_Name, Event_StartDateTime, Event_EndDateTime, Event_Description, " +
                        "Event_OrganiserID, Event_Category, Event_Keywords, Event_Location, Event_Capacity) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
                uniqueEventName,
                System.currentTimeMillis() / 1000,
                System.currentTimeMillis() / 1000 + 3600,
                "Desc", userId, "Category", "Keyword", "Location", 10);

        // Get generated Event ID
        Integer eventId = jdbc.queryForObject(
                "SELECT Event_ID FROM Events WHERE Event_Name = ?",
                Integer.class,
                uniqueEventName);

        // Perform RSVP with correct IDs
        mockMvc.perform(post("/api/rsvp/create")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"eventID\":" + eventId + ",\"userID\":" + userId + "}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists());
        // Integer count = jdbc.queryForObject(
        // "SELECT COUNT(*) FROM Users WHERE User_ID = ?", Integer.class, userId);
        // System.out.println("User row count = " + count);

        jdbc.update(
                "DELETE FROM RSVPs WHERE RSVP_Attendee = ? AND RSVP_Event = ?",
                userId, eventId);
    }

}
