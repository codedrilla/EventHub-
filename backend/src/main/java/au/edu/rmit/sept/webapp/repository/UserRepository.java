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

    public void createEvent(String name, String startDate, String startTime, String endDate, String endTime, String desc, int organiserID, String category, List<String> keywords, String location) {
        String sql = "INSERT INTO Events (Event_Name, Event_StartDateTime, Event_Description, Event_OrganiserID, Event_EndDateTime, Event_Category, Event_Keywords, Event_Location) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        // Combine into LocalDateTime and convert to Unix timestamp
        String dateTimeStrStart = startDate + " " + startTime;
        String dateTimeStrEnd = endDate + " " + endTime;
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        LocalDateTime localDateTimeStart = LocalDateTime.parse(dateTimeStrStart, formatter);
        LocalDateTime localDateTimeEnd = LocalDateTime.parse(dateTimeStrEnd, formatter);
        long unixTimestampStart = Timestamp.valueOf(localDateTimeStart).getTime() / 1000;
        long unixTimestampEnd = Timestamp.valueOf(localDateTimeEnd).getTime() / 1000;

        // Execute insert
        jdbc.update(sql, name, unixTimestampStart, desc, organiserID, unixTimestampEnd, category, String.join(",", keywords), location);
    }

    public void addAttendee(int userID, int eventID){
        String sql = "INSERT INTO RSVPs (EventID, UserID) VALUES (?, ?)";
        jdbc.update(sql, eventID, userID);
    }
}
