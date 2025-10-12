package au.edu.rmit.sept.webapp;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class EditEventTest {

        @Autowired
        private MockMvc mockMvc;

        @Autowired
        private JdbcTemplate jdbc;

        // Positive test case: should update an existing event successfully
        @Test
        void shouldUpdateEventSuccessfully() throws Exception {
                String eventName = "Editable Event " + System.currentTimeMillis();

                // Create a temporary event
                jdbc.update(
                                "INSERT INTO events (\"Event_Name\", \"Event_StartDateTime\", \"Event_EndDateTime\", " +
                                                "\"Event_Description\", \"Event_OrganiserID\", \"Event_Category\", \"Event_Keywords\", "
                                                +
                                                "\"Event_Location\", \"Event_Capacity\") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
                                eventName,
                                System.currentTimeMillis() / 1000,
                                System.currentTimeMillis() / 1000 + 3600,
                                "Before update", 1, "Category", "Keyword", "Old Location", 20);

                Integer eventId = jdbc.queryForObject(
                                "SELECT \"Event_ID\" FROM events WHERE \"Event_Name\" = ?",
                                Integer.class,
                                eventName);

                // Act & Assert — perform PUT request to update event
                mockMvc.perform(put("/api/event/edit/" + eventId)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                                {
                                                  "name": "Updated Event Name",
                                                  "startDate": "2025-10-06",
                                                  "startTime": "12:00",
                                                  "endDate": "2025-10-06",
                                                  "endTime": "14:00",
                                                  "desc": "Updated Description",
                                                  "category": "Updated Category",
                                                  "keywords": ["update", "event"],
                                                  "location": "New Location",
                                                  "capacity": 50
                                                }
                                                """))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.id").value(eventId))
                                .andExpect(jsonPath("$.message").value("Event updated successfully"));

                // Cleanup
                jdbc.update("DELETE FROM events WHERE \"Event_ID\" = ?", eventId);
        }

        // Negative test case: updating non-existent event
        @Test
        void shouldReturnNotFound_whenEventDoesNotExist() throws Exception {
                int fakeEventId = 999999;

                mockMvc.perform(put("/api/event/edit/" + fakeEventId)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                                {
                                                  "name": "Fake Event",
                                                  "startDate": "2025-10-06",
                                                  "startTime": "12:00",
                                                  "endDate": "2025-10-06",
                                                  "endTime": "14:00",
                                                  "desc": "Test",
                                                  "category": "Test",
                                                  "keywords": [],
                                                  "location": "Nowhere",
                                                  "capacity": 10
                                                }
                                                """))
                                .andExpect(status().isNotFound())
                                .andExpect(jsonPath("$.error").value("Event not found or failed to update"));
        }

        // Optional boundary test (can enable later)
        // @Test
        // void shouldHandleInvalidRequestBody() throws Exception {
        // // Invalid body
        // mockMvc.perform(put("/api/event/edit/1")
        // .contentType(MediaType.APPLICATION_JSON)
        // .content("{}"))
        // .andExpect(status().is4xxClientError());
        //
        // // Missing fields
        // mockMvc.perform(put("/api/event/edit/1")
        // .contentType(MediaType.APPLICATION_JSON)
        // .content("{\"name\":\"\"}"))
        // .andExpect(status().is4xxClientError());
        // }
}
