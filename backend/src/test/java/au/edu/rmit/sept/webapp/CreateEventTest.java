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

        // Positive test case for createEvent function
        @Test
        void testCreateEventInsertsRow() {
                // randomise name each time
                String uniqueName = "JUnit Test Event " + System.currentTimeMillis();
                int organiserId = 1;

                // call create event and test if the function throws error or not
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
                                "Virtual Room 1" // location
                ));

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

        // Negative test case - invalid date
        @Test
        void testCreateEventInvalidDate() {
                String uniqueName = "Invalid Date Event " + System.currentTimeMillis();
                int organiserId = 1;

                assertThrows(Exception.class, () -> userService.createEvent(
                                uniqueName,
                                "09-07-2025", // startDate
                                "22:00", // startTime
                                "10-07-2025", // endDate
                                "01:00", // endTime
                                "This is a JUnit test event.", // description
                                organiserId,
                                "Testing", // category
                                List.of("junit", "event"), // keywords
                                "Virtual Room 1" // location
                ));

                // delete it from database
                jdbc.update(
                                "DELETE FROM Events WHERE Event_Name = ? AND Event_OrganiserID = ?",
                                uniqueName, organiserId);
        }

        // Negative test case - start date after end date
        @Test
        void testCreateWithStartDateAfterEndDate() {
                String uniqueName = "Invalid Start End Date " + System.currentTimeMillis();
                int organiserId = 1;

                boolean exceptionThrown = false;
                try {
                        userService.createEvent(
                                        uniqueName,
                                        "2025-09-08", // startDate
                                        "22:00",
                                        "2025-09-07", // endDate earlier
                                        "01:00",
                                        "This is a JUnit test event.",
                                        organiserId,
                                        "Testing",
                                        List.of("junit", "event"),
                                        "Virtual Room 1");
                } catch (Exception e) {
                        exceptionThrown = true;
                        assertThat(e.getMessage()).contains("Start date cannot be after end date");
                }

                Integer count = jdbc.queryForObject(
                                "SELECT COUNT(*) FROM Events WHERE Event_Name = ? AND Event_OrganiserID = ?",
                                Integer.class,
                                uniqueName, organiserId);

                if (exceptionThrown) {
                        // Expected: nothing inserted
                        assertThat(count).isEqualTo(0);
                } else {
                        // If buggy service inserted = clean up to avoid polluting DB
                        assertThat(count).isEqualTo(0); // force test failure
                        jdbc.update("DELETE FROM Events WHERE Event_Name = ? AND Event_OrganiserID = ?",
                                        uniqueName, organiserId);
                }
        }

        // Negative test case: empty event name
        @Test
        void testCreateEventWithEmptyName() {
                int organiserId = 1;
                String emptyName = "";

                boolean exceptionThrown = false;
                try {
                        userService.createEvent(
                                        emptyName,
                                        "2025-09-07", // startDate
                                        "22:00", // startTime
                                        "2025-09-08", // endDate
                                        "01:00", // endTime
                                        "This is a JUnit test event.",
                                        organiserId,
                                        "Testing",
                                        List.of("junit", "event"),
                                        "Virtual Room 1");
                } catch (Exception e) {
                        exceptionThrown = true;
                        assertThat(e.getMessage()).contains("Event name cannot be empty");
                }

                // Verify database state
                Integer count = jdbc.queryForObject(
                                "SELECT COUNT(*) FROM Events WHERE Event_Name = ? AND Event_OrganiserID = ?",
                                Integer.class,
                                emptyName, organiserId);

                if (exceptionThrown) {
                        // Expected case → no record should exist
                        assertThat(count).isEqualTo(0);
                } else {
                        // Buggy service inserted event → fail + cleanup
                        assertThat(count).isEqualTo(0); // force test failure
                        jdbc.update("DELETE FROM Events WHERE Event_Name = ? AND Event_OrganiserID = ?",
                                        emptyName, organiserId);
                }
        }

        // Negative test case: null attendees list
        @Test
        void testCreateEventWithNullAttendees() {
                String uniqueName = "Null Attendees Event " + System.currentTimeMillis();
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
                                List.of(), // keywords
                                "Virtual Room 1" // location
                ));

                // delete it from database
                jdbc.update(
                                "DELETE FROM Events WHERE Event_Name = ? AND Event_OrganiserID = ?",
                                uniqueName, organiserId);
        }

        // Boundary test case: very long event name
        @Test
        void testCreateEventWithLongName() {
                String longName = "E".repeat(255); // assume DB column VARCHAR(255)
                int organiserId = 1;

                assertDoesNotThrow(() -> userService.createEvent(
                                longName,
                                "2025-09-07", // startDate
                                "22:00", // startTime
                                "2025-09-08", // endDate
                                "01:00", // endTime
                                "This is a JUnit test event.", // description
                                organiserId,
                                "Testing", // category
                                List.of("junit", "event"), // keywords
                                "Virtual Room 1" // location
                ));

                Integer count = jdbc.queryForObject(
                                "SELECT COUNT(*) FROM Events WHERE Event_Name = ? AND Event_OrganiserID = ?",
                                Integer.class,
                                longName, organiserId);

                assertThat(count).isEqualTo(1);

                jdbc.update("DELETE FROM Events WHERE Event_Name = ? AND Event_OrganiserID = ?",
                                longName, organiserId);
        }

}
