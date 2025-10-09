package au.edu.rmit.sept.webapp.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;

import java.io.IOException;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Repository;
import org.springframework.web.multipart.MultipartFile;

@Repository
public class UserRepository { // Data access layer
    private final JdbcTemplate jdbc;

    public UserRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }


    public int createEvent(String name, String startDate, String startTime, String endDate, String endTime, String desc,
            int organiserID, String category, List<String> keywords, String location, int capacity) {
        String sql = "INSERT INTO Events (Event_Name, Event_StartDateTime, Event_Description, Event_OrganiserID, Event_EndDateTime, Event_Category, Event_Keywords, Event_Location, Event_Capacity) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        // Combine into LocalDateTime and convert to Unix timestamp
        String dateTimeStrStart = startDate + " " + startTime;
        String dateTimeStrEnd = endDate + " " + endTime;
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        LocalDateTime localDateTimeStart = LocalDateTime.parse(dateTimeStrStart, formatter);
        LocalDateTime localDateTimeEnd = LocalDateTime.parse(dateTimeStrEnd, formatter);
        long unixTimestampStart = Timestamp.valueOf(localDateTimeStart).getTime() / 1000;
        long unixTimestampEnd = Timestamp.valueOf(localDateTimeEnd).getTime() / 1000;

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbc.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, name);
            ps.setLong(2, unixTimestampStart);
            ps.setString(3, desc);
            ps.setInt(4, organiserID);
            ps.setLong(5, unixTimestampEnd);
            ps.setString(6, category);
            ps.setString(7, String.join(",", keywords));
            ps.setString(8, location);
            ps.setInt(9, capacity);
            return ps;
        }, keyHolder);

        return keyHolder.getKey().intValue();
    }

    public boolean deleteEvent(int id) {
        String sql = "DELETE FROM Events WHERE Event_ID = ?";
        int rowsDeleted = jdbc.update(sql, id);
        return rowsDeleted > 0;
    }


    public List<Map<String, Object>> getAllUsers() {
        String sql = "SELECT * FROM Users";
        try {
            return jdbc.queryForList(sql);
        } catch (Exception e) {
            return null;
        }
    }


    public boolean deleteUser(int id) {
        String sql = "DELETE FROM Users WHERE User_ID = ?";
        int rowsDeleted = jdbc.update(sql, id);
        return rowsDeleted > 0;
    }

    public int addAttendee(int userID, int eventID) {

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbc.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(
                    "INSERT INTO RSVPs (RSVP_Attendee, RSVP_Event) VALUES (?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, userID);
            ps.setInt(2, eventID);
            return ps;
        }, keyHolder);

        return keyHolder.getKey().intValue();
    }

    public List<Map<String, Object>> getUpcomingEvents() {
        String sql = "SELECT * FROM Events WHERE Event_StartDateTime > ? AND Event_StartDateTime < ? ORDER BY Event_StartDateTime ASC";
        long currentUnixTime = System.currentTimeMillis() / 1000;
        return jdbc.queryForList(sql, currentUnixTime, (currentUnixTime + (60L * 24 * 60 * 60)));
    }


    public boolean checkRSVP(int userID, int eventID) {
        String query = "SELECT COUNT(*) FROM RSVPs WHERE RSVP_Attendee = ? AND RSVP_Event = ?";
        Integer count = jdbc.queryForObject(query, new Object[]{userID, eventID}, Integer.class);
        return count != null && count > 0;
    }

    public JdbcTemplate getJdbc() {
        return this.jdbc;
    }



    public Map<String, Object> getEventById(int eventId) {
        String sql = "SELECT * FROM Events WHERE Event_ID = ?";
        try {
            return jdbc.queryForMap(sql, eventId); // returns a single row as Map
        } catch (Exception e) {
            return null; // no event found
        }
    }

    public Map<String, Object> getEmailById(int userId) {
        String sql = "SELECT User_Email FROM Users WHERE User_ID = ?";
        try {
            return jdbc.queryForMap(sql, userId); // returns one row as a Map
        } catch (Exception e) {
            return null; // no user found or query failed
        }
    }


    public Map<String, Object> getUserByID(int userID){
        String sql = "SELECT * FROM Users WHERE User_ID = ?";
        try {
            return jdbc.queryForMap(sql, userID);
        } catch (Exception e) {
            return null;
        }
    }



    public Map<String, Object> getEventRSVPs(int eventId) {
        try {
            String rsvpSql = "SELECT RSVP_Attendee FROM RSVPs WHERE RSVP_Event = ?";
            List<Map<String, Object>> rows = jdbc.queryForList(rsvpSql, eventId);
            List<Integer> attendees = new ArrayList<>();
            for (Map<String, Object> row : rows) {
                Object val = row.get("RSVP_Attendee");
                if (val instanceof Number) {
                    attendees.add(((Number) val).intValue());
                } else if (val != null) {
                    attendees.add(Integer.parseInt(val.toString()));
                }
            }

            Map<String, Object> result = new HashMap<>();
            result.put("Event_ID", eventId);
            result.put("RSVP_Attendee", attendees);
            return result;
        } catch (Exception e) {
            return null;
        }
    }


    public Map<String, Object> getUserRSVPs(int userId) {
        try {
            String rsvpSql = "SELECT RSVP_Event FROM RSVPs WHERE RSVP_Attendee = ?";
            List<Map<String, Object>> rows = jdbc.queryForList(rsvpSql, userId);
            List<Integer> events = new ArrayList<>();
            for (Map<String, Object> row : rows) {
                Object val = row.get("RSVP_Event");
                if (val instanceof Number) {
                    events.add(((Number) val).intValue());
                } else if (val != null) {
                    events.add(Integer.parseInt(val.toString()));
                }
            }

            Map<String, Object> result = new HashMap<>();
            result.put("User_ID", userId);
            result.put("RSVP_Event", events);
            return result;
        } catch (Exception e) {
            return null;
        }
    }




    public int registerUser(String firstname, String lastname, String email, String password) {
        String sql = "INSERT INTO Users (User_FirstName, User_Surname, User_Password, User_Email, User_Type) VALUES (?, ?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbc.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, firstname);
            ps.setString(2, lastname);
            ps.setString(3, password);
            ps.setString(4, email);
            ps.setInt(5, 0);
            return ps;
        }, keyHolder);

        return keyHolder.getKey().intValue();
    }

    public int registerOrganiser(String firstname, String lastname, String email, String password) {
        String sql = "INSERT INTO Users (User_FirstName, User_Surname, User_Password, User_Email, User_Type) VALUES (?, ?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbc.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, firstname);
            ps.setString(2, lastname);
            ps.setString(3, password);
            ps.setString(4, email);
            ps.setInt(5, 1);
            return ps;
        }, keyHolder);

        return keyHolder.getKey().intValue();
    }

    public Map<String, Object> login(String email, String password) {
        try {
            String checkUser = "SELECT * FROM Users WHERE User_Email = ? AND User_Password = ?";
            Map<String, Object> user = jdbc.queryForMap(checkUser, email, password);
            return user;
        } catch (Exception e) {
            return null;
        }
    }

    public boolean updateEvent(int eventId, String name, String startDate, String startTime,
                               String endDate, String endTime, String desc,
                               String category, List<String> keywords, String location, int capacity) {
       String sql = "UPDATE Events SET "
               + "Event_Name = ?, "
               + "Event_StartDateTime = ?, "
               + "Event_Description = ?, "
               + "Event_EndDateTime = ?, "
               + "Event_Category = ?, "
               + "Event_Keywords = ?, "
               + "Event_Location = ?, "
               + "Event_Capacity = ? "
               + "WHERE Event_ID = ?";

        // Combine into LocalDateTime and convert to Unix timestamp
        String dateTimeStrStart = startDate + " " + startTime;
        String dateTimeStrEnd = endDate + " " + endTime;
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        LocalDateTime localDateTimeStart = LocalDateTime.parse(dateTimeStrStart, formatter);
        LocalDateTime localDateTimeEnd = LocalDateTime.parse(dateTimeStrEnd, formatter);
        long unixTimestampStart = Timestamp.valueOf(localDateTimeStart).getTime() / 1000;
        long unixTimestampEnd = Timestamp.valueOf(localDateTimeEnd).getTime() / 1000;


        int rowsUpdated = jdbc.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, name);
            ps.setLong(2, unixTimestampStart);
            ps.setString(3, desc);
            ps.setLong(4, unixTimestampEnd);
            ps.setString(5, category);
            ps.setString(6, String.join(",", keywords));
            ps.setString(7, location);
            ps.setInt(8, capacity);
            ps.setInt(9, eventId);
            return ps;
        });
        return rowsUpdated > 0;
    }
    
    public List<Map<String, Object>> getEventsByOrganiser(int organiserID) {
        String sql = "SELECT * FROM Events WHERE Event_OrganiserID = ? ORDER BY Event_StartDateTime ASC";
        return jdbc.queryForList(sql, organiserID);
    }

    public void uploadEventImage(int eventId, MultipartFile file) throws IOException {
        byte[] imageData = file.getBytes();
        String sql = "INSERT INTO Images (Image_Event, Image_Binary) VALUES (?, ?)";
        jdbc.update(sql, eventId, imageData);
    }
}
