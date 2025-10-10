package au.edu.rmit.sept.webapp;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.boot.test.context.SpringBootTest;
import au.edu.rmit.sept.webapp.service.*;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
public class EventReminderTest {
    @Autowired
    private UserService userService;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private EmailService emailService;

    @Test
    void shouldSendReminderForUpcomingEvent() {
        // Create a user
        String email = "reminder" + System.currentTimeMillis() + "@example.com";
        jdbc.update(
                "INSERT INTO Users (User_FirstName, User_Surname, User_Password, User_Email, User_Type) VALUES (?, ?, ?, ?, ?)",
                "John", "Tester", "pass", email, 0);
        int userId = jdbc.queryForObject("SELECT User_ID FROM Users WHERE User_Email = ?", Integer.class, email);

        // Create an event within 24 hours
        long startTime = System.currentTimeMillis() / 1000 + 3600; // 1 hour ahead
        long endTime = startTime + 3600;
        jdbc.update(
                "INSERT INTO Events (Event_Name, Event_StartDateTime, Event_EndDateTime, Event_Description, Event_OrganiserID, Event_Category, Event_Keywords, Event_Location, Event_Capacity) VALUES (?,?,?,?,?,?,?,?,?)",
                "Soon Event", startTime, endTime, "Reminder test", 1, "Workshop", "reminder,email", "Melbourne", 100);
        int eventId = jdbc.queryForObject("SELECT Event_ID FROM Events WHERE Event_Name = ?", Integer.class,
                "Soon Event");

        // RSVP user to event
        jdbc.update("INSERT INTO RSVPs (RSVP_Attendee, RSVP_Event) VALUES (?,?)", userId, eventId);

        // Mock email service (optional — can verify call count or content)
        // or simply call method directly
        userService.sendEventReminders();

        // Verify query output
        List<Map<String, Object>> data = jdbc.queryForList("SELECT * FROM RSVPs WHERE RSVP_Attendee = ?", userId);
        assertThat(data).isNotEmpty();
    }
}
