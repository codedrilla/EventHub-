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

@Service
public class UserService { // Business logic layer
    private final UserRepository userRepository;
    private final JdbcTemplate jdbc;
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
            String checkUser = "SELECT * FROM Users WHERE User_ID = ?";
            if (jdbc.queryForList(checkUser, userID).isEmpty()){
                return -2;
            }
        } catch (Exception e) {
            return -4;
        }
        try {
            String checkUser = "SELECT * FROM RSVPs WHERE RSVP_Attendee = ? AND RSVP_Event = ?";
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


    public boolean deleteEvent(int id) {
        return userRepository.deleteEvent(id);
    }

    public boolean deleteUser(int id) {
        return userRepository.deleteUser(id);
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


    public Map<String, Object> getEventById(int eventId) {
        return userRepository.getEventById(eventId);
    }

    public Map<String, Object> getEmailById(int userId) {
        return userRepository.getEmailById(userId);
    }

    public Map<String, Object> getUserByID(int userID){
        return userRepository.getUserByID(userID);

    }

    public int registerUser(String firstname, String lastname, String email, String password) {
        try {
            String checkUser = "SELECT * FROM Users WHERE User_Email = ?";
            if (!(jdbc.queryForList(checkUser, email).isEmpty())){
                return -1;
            }
        } catch (Exception e) {
            return -2;
        }
        int userID = userRepository.registerUser(firstname, lastname, email, password);
        if (!(userID >= 0)) {
            return -3;
        }
        return userID;
    }

    public int registerOrganiser(String firstname, String lastname, String email, String password) {
        try {
            String checkUser = "SELECT * FROM Users WHERE User_Email = ?";
            if (!(jdbc.queryForList(checkUser, email).isEmpty())){
                return -1;
            }
        } catch (Exception e) {
            return -2;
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

    public boolean updateEvent(int eventId, String name, String startDate, String startTime, String endDate, String endTime, String desc, String category, List<String> keywords, String location, int capacity) {
        return userRepository.updateEvent(eventId, name, startDate, startTime, endDate, endTime, desc, category, keywords, location, capacity);
    }
    public List<Map<String, Object>> getEventsByOrganiser(int organiserID) {
        return userRepository.getEventsByOrganiser(organiserID);
    }

    public List<Map<String, Object>> getEventRecommendationList(int userId) {
        return userRepository.getEventRecommendationList(userId);
    }

    public void uploadEventImage(int eventId, MultipartFile file) throws IOException {
        userRepository.uploadEventImage(eventId, file);
    }
}