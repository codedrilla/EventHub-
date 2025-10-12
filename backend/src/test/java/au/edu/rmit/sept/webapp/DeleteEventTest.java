package au.edu.rmit.sept.webapp;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class DeleteEventTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbc;

    // Positive test case: successfully delete an existing event
    @Test
    void shouldDeleteEventSuccessfully() throws Exception {
        // Arrange — create a temporary event
        String name = "Deletable Event " + System.currentTimeMillis();

        jdbc.update(
            "INSERT INTO events (\"Event_Name\", \"Event_StartDateTime\", \"Event_EndDateTime\", " +
            "\"Event_Description\", \"Event_OrganiserID\", \"Event_Category\", \"Event_Keywords\", " +
            "\"Event_Location\", \"Event_Capacity\") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
            name, 1760000000, 1760003600, "To delete", 1, "Category", "test,delete", "Melbourne", 10);

        Integer eventId = jdbc.queryForObject(
            "SELECT \"Event_ID\" FROM events WHERE \"Event_Name\" = ?", Integer.class, name);

        // Act & Assert — perform delete request
        mockMvc.perform(delete("/api/event/delete/" + eventId)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value("SUCCESSFULLY DELETED EVENT"));

        // Verify deletion
        Integer count = jdbc.queryForObject(
            "SELECT COUNT(*) FROM events WHERE \"Event_ID\" = ?", Integer.class, eventId);

        assertThat(count).isEqualTo(0);
    }

    // Negative test case: event does not exist
    @Test
    void shouldReturnErrorWhenEventDoesNotExist() throws Exception {
        int nonExistentId = 999999;

        mockMvc.perform(delete("/api/event/delete/" + nonExistentId)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotModified())
                .andExpect(jsonPath("$.error").value("FAILED TO DELETE EVENT"));
    }

    // Boundary test case: invalid IDs
    @Test
    void shouldHandleInvalidId() throws Exception {
        // ID = 0 (invalid)
        mockMvc.perform(delete("/api/event/delete/0"))
                .andExpect(status().isNotModified())
                .andExpect(jsonPath("$.error").value("FAILED TO DELETE EVENT"));

        // ID = -1 (negative)
        mockMvc.perform(delete("/api/event/delete/-1"))
                .andExpect(status().isNotModified())
                .andExpect(jsonPath("$.error").value("FAILED TO DELETE EVENT"));
    }
}
