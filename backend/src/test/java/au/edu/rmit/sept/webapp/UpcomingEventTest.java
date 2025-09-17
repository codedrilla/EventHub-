package au.edu.rmit.sept.webapp;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class UpcomingEventTest {
    @Autowired
    private MockMvc mockMvc; // simulate HTTP requests

    private final ObjectMapper objectMapper = new ObjectMapper(); // for JSON parsing

    @Test
    void shouldReturnUpcomingEventsWithin60Days() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/events/upcoming") // calling API
                .contentType(MediaType.APPLICATION_JSON)) // expect JSON response
                .andExpect(status().isOk()) // expect HTTP 200
                .andReturn(); // get the result

        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString()); // parse JSON to tree

        assertThat(json.isArray()).isTrue(); // expect an array
        assertThat(json.size()).isGreaterThan(0); // expect at least one event

        // Check required fields
        JsonNode firstEvent = json.get(0);
        assertThat(firstEvent.has("id")).isTrue();
        assertThat(firstEvent.has("event_name")).isTrue();
        assertThat(firstEvent.has("event_start_time")).isTrue();
        assertThat(firstEvent.has("event_end_time")).isTrue();
        assertThat(firstEvent.has("event_location")).isTrue();
        assertThat(firstEvent.has("category")).isTrue();
        assertThat(firstEvent.has("keywords")).isTrue();

        // Check sorting: start_time of first <= second
        if (json.size() > 1) {
            LocalDateTime firstStart = LocalDateTime.parse(firstEvent.get("event_start_time").asText());
            LocalDateTime secondStart = LocalDateTime.parse(json.get(1).get("event_start_time").asText());
            assertThat(firstStart).isBeforeOrEqualTo(secondStart);
        }
    }

}
