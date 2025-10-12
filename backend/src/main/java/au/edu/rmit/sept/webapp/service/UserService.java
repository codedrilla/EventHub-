package au.edu.rmit.sept.webapp.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import au.edu.rmit.sept.webapp.repository.UserRepository;
import jakarta.mail.Multipart;

import java.util.List;
import java.util.Map;
import java.io.IOException;
import java.sql.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

@Service
public class UserService { // Business logic layer
    private final UserRepository userRepository;
    private final JdbcTemplate jdbc;

    @Autowired
    private EmailService emailService;

    @Autowired
    public UserService(UserRepository userRepository,JdbcTemplate jdbcTemplate) {
        this.userRepository = userRepository;
        this.jdbc = jdbcTemplate;
    }

    public int createEvent(String name, String startDate, String startTime, String endDate, String endTime, String desc, int organiserID, String category, List<String> keywords, String location, int capacity) {
        int eventID = userRepository.createEvent(name, startDate, startTime, endDate, endTime, desc, organiserID, category, keywords, location, capacity);
        if (!(eventID >= 0)) {
            return -1;
        }
        return eventID;
    }

    public int addAttendee(int userID, int eventID) {
        try {
            String checkUser = "SELECT * FROM Users WHERE \"User_ID\" = ?";
            if (jdbc.queryForList(checkUser, userID).isEmpty()){
                return -2;
            }
        } catch (Exception e) {
            return -4;
        }
        try {
            String checkUser = "SELECT * FROM RSVPs WHERE \"RSVP_Attendee\" = ? AND \"RSVP_Event\" = ?";
            if (!(jdbc.queryForList(checkUser, userID, eventID).isEmpty())){
                return -3;
            }
        } catch (Exception e) {
            return -5;
        }
        try {
            int rsvpID = userRepository.addAttendee(userID, eventID);
            if (!(rsvpID >= 0)){
                return -1;
            }
            return rsvpID;
        } catch (Exception e) {
            return -1;
        }

    }


    public List<Map<String, Object>> getAllUsers() {
        return userRepository.getAllUsers();
    }


    public boolean deleteEvent(int ID) {
        return userRepository.deleteEvent(ID);
    }

    public boolean deleteUser(int ID) {
        return userRepository.deleteUser(ID);
    }

    public boolean checkRSVP(int userID, int eventID) {
        return userRepository.checkRSVP(userID, eventID);

    }

    public List<Map<String, Object>> getUpcomingEvents() {
        return userRepository.getUpcomingEvents();
    }

    public Map<String, Object> getEventRSVPs(int eventID) {
        return userRepository.getEventRSVPs(eventID);
    }

    public Map<String, Object> getUserRSVPs(int userID) {
        return userRepository.getUserRSVPs(userID);
    }


    public Map<String, Object> getEventByID(int eventID) {
        return userRepository.getEventByID(eventID);
    }

    public Map<String, Object> getEmailByID(int userID) {
        return userRepository.getEmailByID(userID);
    }

    public Map<String, Object> getUserByID(int userID){
        return userRepository.getUserByID(userID);

    }

    public int registerUser(String firstname, String lastname, String email, String password) {
        try {
            String checkUser = "SELECT * FROM Users WHERE \"User_Email\" = ?";
            if (!(jdbc.queryForList(checkUser, email).isEmpty())){
                return -1;
            }
        } catch (Exception e) {
            return -2;
        }

        try {
            String checkBanned = "SELECT * FROM Bans WHERE \"Ban_Email\" = ?";
            if (!(jdbc.queryForList(checkBanned, email).isEmpty())){
                return -4;
            }
        } catch (Exception e) {
            return -5;
        }

        int userID = userRepository.registerUser(firstname, lastname, email, password);
        if (!(userID >= 0)) {
            return -3;
        }
        return userID;
    }

    public int registerOrganiser(String firstname, String lastname, String email, String password) {
        try {
            String checkUser = "SELECT * FROM Users WHERE \"User_Email\" = ?";
            if (!(jdbc.queryForList(checkUser, email).isEmpty())){
                return -1;
            }
        } catch (Exception e) {
            return -2;
        }

        try {
            String checkBanned = "SELECT * FROM Bans WHERE \"Ban_Email\" = ?";
            if (!(jdbc.queryForList(checkBanned, email).isEmpty())){
                return -4;
            }
        } catch (Exception e) {
            return -5;
        }

        int userID = userRepository.registerOrganiser(firstname, lastname, email, password);
        if (!(userID >= 0)) {
            return -3;
        }
        return userID;
    }

    public Map<String, Object> login(String email, String password) {
        return userRepository.login(email, password);
    }


    public boolean updateEvent(int eventID, String name, String startDate, String startTime, String endDate, String endTime, String desc, String category, List<String> keywords, String location, int capacity) {
        return userRepository.updateEvent(eventID, name, startDate, startTime, endDate, endTime, desc, category, keywords, location, capacity);
    }
    public List<Map<String, Object>> getEventsByOrganiser(int organiserID) {
        return userRepository.getEventsByOrganiser(organiserID);
    }

    @Scheduled(cron = "0 */2 * * * *", zone = "Australia/Melbourne")
    public void sendEventReminders() {
        System.out.println("[UserService] Running scheduled event reminder task...");

        List<Map<String, Object>> attendees = userRepository.getUpcomingEventAttendeeDetails();
        System.out.println("[UserService] Attendees fetched: " + (attendees == null ? 0 : attendees.size()));

        if (attendees == null || attendees.isEmpty()) {
            System.out.println("[UserService] No attendees found. Exiting.");
            return;
        }

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
                .withZone(ZoneId.of("Australia/Melbourne"));

        int sentCount = 0;

        for (Map<String, Object> user : attendees) {
            String email = (String) user.get("user_email");
            String firstName = (String) user.get("user_firstname");
            List<Map<String, Object>> events = (List<Map<String, Object>>) user.get("events");

            if (email == null || events == null || events.isEmpty()) continue;

            System.out.println("[UserService] Preparing reminder for: " + email + " (" + events.size() + " events)");

            StringBuilder message = new StringBuilder();
            message.append("Hi ").append(firstName).append(",\n\n")
                .append("Here are your upcoming events:\n");

            for (Map<String, Object> e : events) {
                Object startObj = e.get("event_startdatetime");
                String formattedStart = "(unknown time)";
                if (startObj != null) {
                    try {
                        long unixSeconds = Long.parseLong(startObj.toString());
                        formattedStart = formatter.format(Instant.ofEpochSecond(unixSeconds));
                    } catch (NumberFormatException ignored) {}
                }
                message.append("- ")
                    .append(e.get("event_name"))
                    .append(" at ")
                    .append(e.get("event_location"))
                    .append(" (")
                    .append(formattedStart)
                    .append(")\n");
            }

            message.append("\nSee you soon!\n");

            if (message.toString().contains("- ")) {
                System.out.println("[UserService] Sending email to " + email);
                emailService.sendRSVPConfirmation(email, "Your upcoming events", message.toString());
                sentCount++;
            }
        }

        System.out.println("[UserService] ✅ Finished sending reminders. Total sent: " + sentCount);
    }


    public List<Map<String, Object>> getEventRecommendationList(int userID) {
        return userRepository.getEventRecommendationList(userID);
    }

    public boolean uploadEventImage(int eventID, MultipartFile file) throws IOException {
        return userRepository.uploadEventImage(eventID, file);
    }

    public List<Integer> getEventImageIDs(int eventID) {
        return userRepository.getEventImageIDs(eventID);
    }

    public byte[] getImageData(int imageID) {
        return userRepository.getImageData(imageID);
    }


    public boolean banUser(int userID) {
        return userRepository.banUser(userID);
    }

    public boolean submitFeedback(int feedbackEvent, short feedbackRating, String feedbackComment, int feedbackUser) {
        return userRepository.submitFeedback(feedbackEvent, feedbackRating, feedbackComment, feedbackUser);
    }


    public List<Map<String, Object>> getEventFeedback(int eventID) {
        return userRepository.getEventFeedback(eventID);
    }
}