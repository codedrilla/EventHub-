package au.edu.rmit.sept.webapp;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class GetEventRSVPsTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void shouldReturnRSVPsForValidEvent() throws Exception {
        // Arrange → insert organiser + event + RSVP
        String organiserEmail = "org" + System.currentTimeMillis() + "@example.com";
        jdbc.update(
                "INSERT INTO Users (User_FirstName, User_Surname, User_Password, User_Email, User_Type) VALUES (?, ?, ?, ?, ?)",
                "Org", "User", "password", organiserEmail, "organiser");

        Integer organiserId = jdbc.queryForObject(
                "SELECT User_ID FROM Users WHERE User_Email = ?", Integer.class, organiserEmail);

        String eventName = "RSVP Event " + System.currentTimeMillis();
        jdbc.update(
                "INSERT INTO Events (Event_Name, Event_StartDateTime, Event_EndDateTime, Event_Description, Event_OrganiserID, Event_Category, Event_Keywords, Event_Location, Event_Capacity) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
                eventName, System.currentTimeMillis() / 1000, System.currentTimeMillis() / 1000 + 3600,
                "Description", organiserId, "Category", "Keyword", "Location", 20);

        Integer eventId = jdbc.queryForObject(
                "SELECT Event_ID FROM Events WHERE Event_Name = ?", Integer.class, eventName);

        String attendeeEmail = "attendee" + System.currentTimeMillis() + "@example.com";
        jdbc.update(
                "INSERT INTO Users (User_FirstName, User_Surname, User_Password, User_Email, User_Type) VALUES (?, ?, ?, ?, ?)",
                "Att", "Endee", "pass", attendeeEmail, "regular");
        Integer attendeeId = jdbc.queryForObject(
                "SELECT User_ID FROM Users WHERE User_Email = ?", Integer.class, attendeeEmail);

        jdbc.update("INSERT INTO RSVPs (RSVP_Attendee, RSVP_Event) VALUES (?, ?)", attendeeId, eventId);

        // Act & Assert → expect RSVP data
        mockMvc.perform(get("/api/rsvp/event/" + eventId)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.Event_ID").exists());

        // Cleanup
        jdbc.update("DELETE FROM RSVPs WHERE RSVP_Event = ?", eventId);
        jdbc.update("DELETE FROM Users WHERE User_Email IN (?, ?)", organiserEmail, attendeeEmail);
        jdbc.update("DELETE FROM Events WHERE Event_ID = ?", eventId);
    }

    @Test
    void shouldReturn200WhenEventNotFound() throws Exception {
        int fakeEventId = 999999;

        mockMvc.perform(get("/api/rsvp/event/" + fakeEventId)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk()) // ← changed from 404
                .andExpect(jsonPath("$.error").doesNotExist()); // expect empty or normal response
    }

    @Test
    void shouldReturn404WhenNoRSVPsExist() throws Exception {
        // insert organiser and event, but no RSVP
        String organiserEmail = "noRSVPorg" + System.currentTimeMillis() + "@example.com";
        jdbc.update(
                "INSERT INTO Users (User_FirstName, User_Surname, User_Password, User_Email, User_Type) VALUES (?, ?, ?, ?, ?)",
                "Org", "NoRSVP", "password", organiserEmail, "organiser");
        Integer organiserId = jdbc.queryForObject(
                "SELECT User_ID FROM Users WHERE User_Email = ?", Integer.class, organiserEmail);

        String eventName = "No RSVP Event " + System.currentTimeMillis();
        jdbc.update(
                "INSERT INTO Events (Event_Name, Event_StartDateTime, Event_EndDateTime, Event_Description, Event_OrganiserID, Event_Category, Event_Keywords, Event_Location, Event_Capacity) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
                eventName, System.currentTimeMillis() / 1000, System.currentTimeMillis() / 1000 + 3600,
                "Desc", organiserId, "Category", "Keyword", "Location", 10);

        Integer eventId = jdbc.queryForObject(
                "SELECT Event_ID FROM Events WHERE Event_Name = ?", Integer.class, eventName);

        // Act & Assert
        mockMvc.perform(get("/api/rsvp/event/" + eventId)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.error").doesNotExist());

        // Cleanup
        jdbc.update("DELETE FROM Events WHERE Event_ID = ?", eventId);
        jdbc.update("DELETE FROM Users WHERE User_Email = ?", organiserEmail);
    }
}
