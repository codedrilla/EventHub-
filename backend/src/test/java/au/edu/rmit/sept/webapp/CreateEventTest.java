package au.edu.rmit.sept.webapp;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.boot.test.context.SpringBootTest;
import au.edu.rmit.sept.webapp.service.UserService;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
class CreateEventTest {
        @Autowired
        private UserService userService;
        @Autowired
        private JdbcTemplate jdbc;

        @Test
        void testCreateEventInsertsRow() {
                // randomise name each time
                String uniqueName = "JUnit Test Event " + System.currentTimeMillis();
                int organiserId = 1;

                assertDoesNotThrow(() -> userService.createEvent(
                                uniqueName,
                                "2025-09-07", // startDate
                                "22:00", // startTime
                                "2025-09-08", // endDate
                                "01:00", // endTime
                                "This is a JUnit test event.", // description
                                organiserId,
                                "Testing", // category
                                List.of("junit", "event"), // keywords
                                "Virtual Room 1", // location
                                100));

                // check if the event is actually created and exist in the database
                Integer count = jdbc.queryForObject(
                                "SELECT COUNT(*) FROM Events WHERE Event_Name = ? AND Event_OrganiserID = ?",
                                Integer.class,
                                uniqueName, organiserId);

                assertThat(count).isEqualTo(1);

                // delete it from database
                jdbc.update(
                                "DELETE FROM Events WHERE Event_Name = ? AND Event_OrganiserID = ?",
                                uniqueName, organiserId);
        }
}
