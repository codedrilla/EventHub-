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
				"2025-09-07",
				"22:00",
				"This is a JUnit test event.",
				List.of("alice", "bob"),
				organiserId));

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

	// Negative test case for createEvent function - invalid date
	@Test
	void testCreateEventInvalidDate() {
		String uniqueName = "Invalid Date Event " + System.currentTimeMillis();
		int organiserId = 1;

		assertThrows(Exception.class, () -> userService.createEvent(
				uniqueName,
				"09-07-2025", // wrong format (should be yyyy-MM-dd)
				"22:00",
				"This should fail due to bad date.",
				List.of("alice"),
				organiserId));
	}

}
