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
public class GetEventByIdTest {

        @Autowired
        private MockMvc mockMvc;

        @Autowired
        private JdbcTemplate jdbc;

        // Positive test case — event exists
        @Test
        void shouldReturnEventById_whenEventExists() throws Exception {
                String uniqueEventName = "EventById " + System.currentTimeMillis();

                // Insert test event
                jdbc.update(
                                "INSERT INTO events (\"Event_Name\", \"Event_StartDateTime\", \"Event_EndDateTime\", " +
                                                "\"Event_Description\", \"Event_OrganiserID\", \"Event_Category\", \"Event_Keywords\", "
                                                +
                                                "\"Event_Location\", \"Event_Capacity\") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
                                uniqueEventName,
                                System.currentTimeMillis() / 1000,
                                System.currentTimeMillis() / 1000 + 3600,
                                "Test event for GetEventById",
                                1, "Category", "Keyword", "Location", 50);

                Integer eventId = jdbc.queryForObject(
                                "SELECT \"Event_ID\" FROM events WHERE \"Event_Name\" = ?",
                                Integer.class,
                                uniqueEventName);

                // Perform GET request and validate response
                mockMvc.perform(get("/api/event")
                                .param("id", eventId.toString())
                                .contentType(MediaType.APPLICATION_JSON))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.Event_Name").value(uniqueEventName))
                                .andExpect(jsonPath("$.Event_ID").value(eventId))
                                .andExpect(jsonPath("$.Event_Description").value("Test event for GetEventById"));

                // Cleanup
                jdbc.update("DELETE FROM events WHERE \"Event_ID\" = ?", eventId);
        }

        // Negative test case — event not found
        @Test
        void shouldReturnNotFound_whenEventDoesNotExist() throws Exception {
                int fakeEventId = 999999;

                mockMvc.perform(get("/api/event")
                                .param("id", String.valueOf(fakeEventId))
                                .contentType(MediaType.APPLICATION_JSON))
                                .andExpect(status().isNotFound())
                                .andExpect(jsonPath("$.error").value("Event not found"));
        }
}
