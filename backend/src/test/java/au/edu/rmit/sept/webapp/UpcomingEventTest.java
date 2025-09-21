package au.edu.rmit.sept.webapp;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.sql.Timestamp;
import java.util.List;
import java.util.Map;

import org.hamcrest.Matchers;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import au.edu.rmit.sept.webapp.service.UserService;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@Rollback
public class UpcomingEventTest {
    @Autowired
    private MockMvc mockMvc; // simulate HTTP requests
    @Autowired
    private UserService userService;
    @Autowired
    private JdbcTemplate jdbc;

    private long toUnix(LocalDateTime dateTime) {
        return Timestamp.valueOf(dateTime).getTime() / 1000;
    }

    @Test
    void shouldReturnOnlyUpcomingEventsWithin60Days() {
        // Arrange → insert events: one in 30 days, one in 90 days, one yesterday
        LocalDateTime now = LocalDateTime.now();
        long startIn30Days = toUnix(now.plusDays(30));
        long endIn30Days = toUnix(now.plusDays(30).plusHours(2));

        long startIn90Days = toUnix(now.plusDays(90));
        long endIn90Days = toUnix(now.plusDays(90).plusHours(2));

        long startYesterday = toUnix(now.minusDays(1));
        long endYesterday = toUnix(now.minusDays(1).plusHours(2));

        jdbc.update(
                "INSERT INTO Events (Event_Name, Event_StartDateTime, Event_EndDateTime, Event_Description, Event_OrganiserID, Event_Category, Event_Keywords, Event_Location) VALUES (?,?,?,?,?,?,?,?)",
                "Valid Event", startIn30Days, endIn30Days, "desc", 1, "category", "test", "Melbourne");
        jdbc.update(
                "INSERT INTO Events (Event_Name, Event_StartDateTime, Event_EndDateTime, Event_Description, Event_OrganiserID, Event_Category, Event_Keywords, Event_Location) VALUES (?,?,?,?,?,?,?,?)",
                "Too Far Event", startIn90Days, endIn90Days, "desc", 1, "category", "test", "Sydney");
        jdbc.update(
                "INSERT INTO Events (Event_Name, Event_StartDateTime, Event_EndDateTime, Event_Description, Event_OrganiserID, Event_Category, Event_Keywords, Event_Location) VALUES (?,?,?,?,?,?,?,?)",
                "Past Event", startYesterday, endYesterday, "desc", 1, "category", "test", "Brisbane");

        // Act → call service
        List<Map<String, Object>> results = userService.getUpcomingEvents();

        // Assert → only the 30-day event is returned
        assertThat(results)
                .extracting(e -> e.get("Event_Name"))
                .contains("Valid Event")
                .doesNotContain("Too Far Event", "Past Event");
    }

    @Test
    void jsonShouldReturnUpcomingEvents() throws Exception {

        MvcResult result = mockMvc.perform(get("/api/events/upcoming")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andReturn();

        // 🔍 Print the raw JSON response
        String jsonResponse = result.getResponse().getContentAsString();
        System.out.println("JSON Response:\n" + jsonResponse);

        mockMvc.perform(get("/api/events/upcoming"))
                // check HTTP status
                .andExpect(status().isOk())
                // check that the response is JSON
                .andExpect(content().contentType("application/json"))
                // check that the response is an array
                .andExpect(jsonPath("$").isArray())
                // check at least 1 event exists
                .andExpect(jsonPath("$.length()").isNotEmpty())
                // check specific fields exist for the first event
                .andExpect(jsonPath("$[0].Event_ID").exists())
                .andExpect(jsonPath("$[0].Event_Name").exists())
                .andExpect(jsonPath("$[0].Event_StartDateTime").exists())
                .andExpect(jsonPath("$[0].Event_EndDateTime").exists())
                .andExpect(jsonPath("$[0].Event_Description").exists())
                .andExpect(jsonPath("$[0].Event_OrganiserID").exists())
                .andExpect(jsonPath("$[0].Event_Category").exists())
                .andExpect(jsonPath("$[0].Event_Keywords").exists())
                .andExpect(jsonPath("$[0].Event_Location").value(org.hamcrest.Matchers.nullValue())); // allow null
                                                                                                      // location

    }

    @Test
    void upcomingEventsShouldBeSortedAscending_serviceLevel() {
        // Act
        List<Map<String, Object>> events = userService.getUpcomingEvents();

        assertThat(events.size()).isGreaterThan(1); // need at least 2 events

        long prevStart = Long.MIN_VALUE;
        for (Map<String, Object> event : events) {
            long currentStart = ((Number) event.get("Event_StartDateTime")).longValue();
            // Assert that each start time is >= previous one
            assertThat(currentStart).isGreaterThanOrEqualTo(prevStart);
            prevStart = currentStart;
        }
    }

    @Test
    void shouldReturnEmptyListWhenNoUpcomingEvents_serviceLevel() {
        // Arrange → clear all events first
        jdbc.update("DELETE FROM Events");

        // Act
        List<Map<String, Object>> events = userService.getUpcomingEvents();

        // Assert
        assertThat(events).isEmpty();
    }

    @Test
    void shouldReturnEmptyArrayWhenNoUpcomingEvents_apiLevel() throws Exception {
        // Arrange → clear all events first
        jdbc.update("DELETE FROM Events");

        // Act & Assert
        mockMvc.perform(get("/api/events/upcoming"))
                .andExpect(status().isOk())
                .andExpect(content().contentType("application/json"))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0)); // ✅ ensure empty array
    }

    @Test
    void shouldExcludeEventStartingExactlyNow_serviceLevel() {
        // Arrange
        LocalDateTime now = LocalDateTime.now();
        long startNow = toUnix(now);
        long endNow = toUnix(now.plusHours(3));

        jdbc.update(
                "INSERT INTO Events (Event_Name, Event_StartDateTime, Event_EndDateTime, Event_Description, Event_OrganiserID, Event_Category, Event_Keywords, Event_Location) VALUES (?,?,?,?,?,?,?,?)",
                "Boundary Now Event", startNow, endNow, "desc", 1, "category", "test", "Melbourne");

        // Act
        List<Map<String, Object>> results = userService.getUpcomingEvents();

        // Assert → should include "Boundary Now Event"
        assertThat(results)
                .extracting(e -> e.get("Event_Name"))
                .doesNotContain("Boundary Now Event");
    }
}
