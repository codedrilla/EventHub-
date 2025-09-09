package au.edu.rmit.sept.webapp.repository;
import org.springframework.jdbc.core.JdbcTemplate;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import org.springframework.stereotype.Repository;

@Repository
public class UserRepository { //Data access layer
    private final JdbcTemplate jdbc;

    public UserRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    public void createEvent(String name, String date, String time, String desc, List<String> attendees, int organiserID) {
        String sql = "INSERT INTO Events (Event_Name, Event_DateTime, Event_Description, Event_Attendees, Event_OrganiserID) "
                   + "VALUES (?, ?, ?, ?, ?)";

        // Combine into LocalDateTime and convert to Unix timestamp
        String dateTimeStr = date + " " + time;
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        LocalDateTime localDateTime = LocalDateTime.parse(dateTimeStr, formatter);
        long unixTimestamp = Timestamp.valueOf(localDateTime).getTime() / 1000;

        String attendeesStr = String.join(",", attendees);

        // Execute insert
        jdbc.update(sql, name, unixTimestamp, desc, attendeesStr, organiserID);
    }
}
