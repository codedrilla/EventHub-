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
import java.util.Arrays;
import java.util.Collections;
import java.util.stream.Collectors;
import java.util.LinkedHashMap;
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
        String sql = "INSERT INTO Events (\"Event_Name\", \"Event_StartDateTime\", \"Event_Description\", \"Event_OrganiserID\", \"Event_EndDateTime\", \"Event_Category\", \"Event_Keywords\", \"Event_Location\", \"Event_Capacity\") "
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
            PreparedStatement ps = connection.prepareStatement(sql, new String[]{"Event_ID"});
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

    public boolean deleteEvent(int ID) {
        String sql = "DELETE FROM Events WHERE \"Event_ID\" = ?";
        int rowsDeleted = jdbc.update(sql, ID);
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


    public boolean deleteUser(int ID) {
        String sql = "DELETE FROM Users WHERE \"User_ID\" = ?";
        int rowsDeleted = jdbc.update(sql, ID);
        return rowsDeleted > 0;
    }

    public int addAttendee(int userID, int eventID) {

        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbc.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(
                    "INSERT INTO RSVPs (\"RSVP_Attendee\", \"RSVP_Event\") VALUES (?, ?)",
                    new String[]{"RSVP_ID"});
            ps.setInt(1, userID);
            ps.setInt(2, eventID);
            return ps;
        }, keyHolder);

        return keyHolder.getKey().intValue();
    }

    public List<Map<String, Object>> getUpcomingEvents() {
        String sql = "SELECT * FROM Events WHERE \"Event_StartDateTime\" > ? AND \"Event_StartDateTime\" < ? ORDER BY \"Event_StartDateTime\" ASC";
        long currentUnixTime = System.currentTimeMillis() / 1000;
        return jdbc.queryForList(sql, currentUnixTime, (currentUnixTime + (60L * 24 * 60 * 60)));
    }


    public boolean checkRSVP(int userID, int eventID) {
        String query = "SELECT COUNT(*) FROM RSVPs WHERE \"RSVP_Attendee\" = ? AND \"RSVP_Event\" = ?";
        Integer count = jdbc.queryForObject(query, new Object[]{userID, eventID}, Integer.class);
        return count != null && count > 0;
    }

    public JdbcTemplate getJdbc() {
        return this.jdbc;
    }



    public Map<String, Object> getEventByID(int eventID) {
        String sql = "SELECT * FROM Events WHERE \"Event_ID\" = ?";
        try {
            return jdbc.queryForMap(sql, eventID); // returns a single row as Map
        } catch (Exception e) {
            return null; // no event found
        }
    }

    public Map<String, Object> getEmailByID(int userID) {
        String sql = "SELECT \"User_Email\" FROM Users WHERE \"User_ID\" = ?";
        try {
            return jdbc.queryForMap(sql, userID); // returns one row as a Map
        } catch (Exception e) {
            return null; // no user found or query failed
        }
    }


    public Map<String, Object> getUserByID(int userID){
        String sql = "SELECT * FROM Users WHERE \"User_ID\" = ?";
        try {
            return jdbc.queryForMap(sql, userID);
        } catch (Exception e) {
            return null;
        }
    }



    public Map<String, Object> getEventRSVPs(int eventID) {
        try {
            String rsvpSql = "SELECT \"RSVP_Attendee\" FROM RSVPs WHERE \"RSVP_Event\" = ?";
            List<Map<String, Object>> rows = jdbc.queryForList(rsvpSql, eventID);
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
            result.put("Event_ID", eventID);
            result.put("RSVP_Attendee", attendees);
            return result;
        } catch (Exception e) {
            return null;
        }
    }


    public Map<String, Object> getUserRSVPs(int userID) {
        try {
            String rsvpSql = "SELECT \"RSVP_Event\" FROM RSVPs WHERE \"RSVP_Attendee\" = ?";
            List<Map<String, Object>> rows = jdbc.queryForList(rsvpSql, userID);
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
            result.put("User_ID", userID);
            result.put("RSVP_Event", events);
            return result;
        } catch (Exception e) {
            return null;
        }
    }

    
    public List<Map<String, Object>> getUpcomingEventAttendeeDetails() {
        try {
            System.out.println("[UserRepository] Fetching upcoming event attendee details...");

            List<Map<String, Object>> rsvps = jdbc.queryForList("SELECT * FROM rsvps");
            List<Map<String, Object>> users = jdbc.queryForList("SELECT * FROM users");
            List<Map<String, Object>> events = jdbc.queryForList("SELECT * FROM events");

            System.out.println("[UserRepository] Loaded RSVPs: " + rsvps.size() +
                            ", Users: " + users.size() +
                            ", Events: " + events.size());

            Map<Object, Map<String, Object>> userMap = new HashMap<>();
            for (Map<String, Object> u : users) userMap.put(u.get("user_id"), u);

            Map<Object, Map<String, Object>> eventMap = new HashMap<>();
            for (Map<String, Object> e : events) eventMap.put(e.get("event_id"), e);

            long now = System.currentTimeMillis() / 1000;
            long nextDay = now + 24 * 60 * 60;

            Map<String, Map<String, Object>> grouped = new LinkedHashMap<>();

            for (Map<String, Object> rsvp : rsvps) {
                Object eventId = rsvp.get("rsvp_event");
                Object userId = rsvp.get("rsvp_attendee");

                Map<String, Object> event = eventMap.get(eventId);
                Map<String, Object> user = userMap.get(userId);

                if (event == null || user == null) continue;

                Object startObj = event.get("event_startdatetime");
                if (startObj == null) continue;

                long startTime;
                try {
                    startTime = Long.parseLong(startObj.toString());
                } catch (NumberFormatException e) {
                    continue;
                }

                if (startTime < now || startTime > nextDay) continue;

                String email = (String) user.get("user_email");

                grouped.computeIfAbsent(email, k -> {
                    Map<String, Object> userData = new HashMap<>();
                    userData.put("user_email", email);
                    userData.put("user_firstname", user.get("user_firstname"));
                    userData.put("events", new ArrayList<Map<String, Object>>());
                    return userData;
                });

                List<Map<String, Object>> userEvents = (List<Map<String, Object>>) grouped.get(email).get("events");
                userEvents.add(Map.of(
                    "event_name", event.get("event_name"),
                    "event_startdatetime", event.get("event_startdatetime"),
                    "event_enddatetime", event.get("event_enddatetime"),
                    "event_location", event.get("event_location"),
                    "rsvp_id", rsvp.get("rsvp_id")
                ));
            }

            System.out.println("[UserRepository] Grouped users with upcoming events: " + grouped.size());
            return new ArrayList<>(grouped.values());

        } catch (Exception ex) {
            ex.printStackTrace();
            return Collections.emptyList();
        }
    }


    public List<String> getEventKeywords(int eventID) {
        String sql = "SELECT \"Event_Keywords\" FROM Events WHERE \"Event_ID\" = ?";
        try {
            String keywords = jdbc.queryForObject(sql, String.class, eventID);
            if (keywords != null && !keywords.isEmpty()) {
                // Split by commas and trim whitespace around each keyword
                return Arrays.stream(keywords.split(","))
                            .map(String::trim)
                            .filter(k -> !k.isEmpty())
                            .collect(Collectors.toList());
            } else {
                return Collections.emptyList();
            }
        } catch (Exception e) {
            System.out.println(e.getMessage());
            return Collections.emptyList();
        }
    }

    public List<Map<String, Object>> getEventRecommendationList(int userID) {
        Map<String, Object> userRSVPs = this.getUserRSVPs(userID);
        List<Integer> rsvpEventIDs = (List<Integer>) userRSVPs.get("RSVP_Event");

        // No RSVPS
        if (rsvpEventIDs == null || rsvpEventIDs.isEmpty()) {
            return null;
        }
        
        Map<String, Integer> keywordCount = new HashMap<>();
        for (int eventID : rsvpEventIDs) {
            List<String> keywords = this.getEventKeywords(eventID);
            for (String keyword : keywords) {
                keywordCount.put(keyword, keywordCount.getOrDefault(keyword, 0) + 1);
            }
        }
        
        if (keywordCount.isEmpty()) {
            return null;
        }

        // Find the max occurrence value
        int maxCount = Collections.max(keywordCount.values());
        List<String> mostCommonKeywords = keywordCount.entrySet().stream()
                .filter(e -> e.getValue() == maxCount)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());


        // Now go through all the events they have not RSVP to
        String keywordCondition = mostCommonKeywords.stream()
                .map(k -> "\"Event_Keywords\" LIKE ?")
                .collect(Collectors.joining(" OR "));

        StringBuilder sql = new StringBuilder(
            "SELECT * FROM Events WHERE (" + keywordCondition + ")"
        );

        // Exclude already RSVP’d events
        String notInClause = rsvpEventIDs.stream()
                .map(ID -> "?")
                .collect(Collectors.joining(","));
        sql.append(" AND \"Event_ID\" NOT IN (" + notInClause + ")");

        // Optionally, recommend only *upcoming* events
        sql.append(" AND \"Event_StartDateTime\" > ? ORDER BY \"Event_StartDateTime\" ASC");

        List<Object> params = new ArrayList<>();
        for (String keyword : mostCommonKeywords) {
            params.add("%" + keyword + "%");
        }
        params.addAll(rsvpEventIDs);
        params.add(System.currentTimeMillis() / 1000);

        return jdbc.queryForList(sql.toString(), params.toArray());
    }

    public int registerUser(String firstname, String lastname, String email, String password) {
        String sql = "INSERT INTO Users (\"User_FirstName\", \"User_Surname\", \"User_Password\", \"User_Email\", \"User_Type\") VALUES (?, ?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbc.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, new String[]{"User_ID"});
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
        String sql = "INSERT INTO Users (\"User_FirstName\", \"User_Surname\", \"User_Password\", \"User_Email\", \"User_Type\") VALUES (?, ?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();

        jdbc.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, new String[]{"User_ID"});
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
            String checkUser = "SELECT * FROM Users WHERE \"User_Email\" = ? AND \"User_Password\" = ?";
            Map<String, Object> user = jdbc.queryForMap(checkUser, email, password);
            return user;
        } catch (Exception e) {
            return null;
        }
    }

    public boolean updateEvent(int eventID, String name, String startDate, String startTime,
                               String endDate, String endTime, String desc,
                               String category, List<String> keywords, String location, int capacity) {
       String sql = "UPDATE Events SET "
               + "\"Event_Name\" = ?, "
               + "\"Event_StartDateTime\" = ?, "
               + "\"Event_Description\" = ?, "
               + "\"Event_EndDateTime\" = ?, "
               + "\"Event_Category\" = ?, "
               + "\"Event_Keywords\" = ?, "
               + "\"Event_Location\" = ?, "
               + "\"Event_Capacity\" = ? "
               + "WHERE \"Event_ID\" = ?";

        // Combine into LocalDateTime and convert to Unix timestamp
        String dateTimeStrStart = startDate + " " + startTime;
        String dateTimeStrEnd = endDate + " " + endTime;
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        LocalDateTime localDateTimeStart = LocalDateTime.parse(dateTimeStrStart, formatter);
        LocalDateTime localDateTimeEnd = LocalDateTime.parse(dateTimeStrEnd, formatter);
        long unixTimestampStart = Timestamp.valueOf(localDateTimeStart).getTime() / 1000;
        long unixTimestampEnd = Timestamp.valueOf(localDateTimeEnd).getTime() / 1000;


        int rowsUpdated = jdbc.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, new String[]{"Event_ID"});
            ps.setString(1, name);
            ps.setLong(2, unixTimestampStart);
            ps.setString(3, desc);
            ps.setLong(4, unixTimestampEnd);
            ps.setString(5, category);
            ps.setString(6, String.join(",", keywords));
            ps.setString(7, location);
            ps.setInt(8, capacity);
            ps.setInt(9, eventID);
            return ps;
        });
        return rowsUpdated > 0;
    }
    
    public List<Map<String, Object>> getEventsByOrganiser(int organiserID) {
        String sql = "SELECT * FROM Events WHERE \"Event_OrganiserID\" = ? ORDER BY \"Event_StartDateTime\" ASC";
        return jdbc.queryForList(sql, organiserID);
    }

    public boolean uploadEventImage(int eventID, MultipartFile file) throws IOException {
        byte[] imageData = file.getBytes();
        String sql = "INSERT INTO Images (\"Image_Event\", \"Image_Binary\") VALUES (?, ?)";
        int rowsUpdated = jdbc.update(sql, eventID, imageData);
        return rowsUpdated >= 0;
    }

    public List<Integer> getEventImageIDs(int eventID) {
        String sql = "SELECT \"Image_ID\" FROM Images WHERE \"Image_Event\" = ?";
        try {
            List<Integer> images = jdbc.query(sql, (rs, rowNum) -> rs.getInt("Image_ID"), eventID);
            return images;
        } catch (Exception e) {
            return null;
        }
    }

    public byte[] getImageData(int imageID) {
        String sql = "SELECT \"Image_Binary\" FROM Images WHERE \"Image_ID\" = ?";
        try {
            byte[] imageData = jdbc.queryForObject(sql, byte[].class, imageID);
            return imageData;
        } catch (Exception e) {
            return null;
        }
    }

    public boolean banUser(int userID) {
        String sql = "INSERT INTO Bans (\"Ban_Email\") VALUES (?)";
        Map<String, Object> user = this.getUserByID(userID);
        if (user == null || !user.containsKey("User_Email")) {
            return false;
        }
        String email = (String) user.get("User_Email");
        int rowsUpdated = jdbc.update(sql, email);
        return rowsUpdated > 0;
    }


    public boolean submitFeedback(int feedbackEvent, short feedbackRating, String feedbackComment, int feedbackUser) {
        String sql = "INSERT INTO Feedback (\"Feedback_Event\", \"Feedback_Rating\", \"Feedback_Comment\", \"Feedback_User\") VALUES (?, ?, ?, ?)";
        int rowsUpdated = jdbc.update(sql, feedbackEvent, feedbackRating, feedbackComment, feedbackUser);
        return rowsUpdated > 0;
    }


    public List<Map<String, Object>> getEventFeedback(int eventID) {
        String sql = "SELECT * FROM Feedback WHERE \"Feedback_Event\" = ?";
        try {
            return jdbc.queryForList(sql, eventID);
        } catch (Exception e) {
            return null;
        }
    }
}
