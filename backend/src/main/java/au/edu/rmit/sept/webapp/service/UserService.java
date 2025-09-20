package au.edu.rmit.sept.webapp.service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import au.edu.rmit.sept.webapp.repository.UserRepository;
import java.util.List;
import java.util.Map;
import java.sql.*;
import org.springframework.jdbc.core.JdbcTemplate;

@Service
public class UserService { //Business logic layer
    private final UserRepository userRepository;

    @Autowired
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public int createEvent(String name, String startDate, String startTime, String endDate, String endTime, String desc, int organiserID, String category, List<String> keywords, String location) {
        int eventID = userRepository.createEvent(name, startDate, startTime, endDate, endTime, desc, organiserID, category, keywords, location);
        if (!(eventID >= 0)){
            return -1;
        }
        return eventID;
    }

    public int addAttendee(int userID, int eventID){
        try {
            JdbcTemplate jdbc = new JdbcTemplate();
            String checkUser = "SELECT * FROM Users WHERE UserID = ?";
            if (jdbc.queryForList(checkUser, userID).isEmpty()){
                return -2;
            }
        } catch (Exception e) {
            return -2;
        }
        int rsvpID = userRepository.addAttendee(userID, eventID);
        if (!(rsvpID >= 0)){
            return -1;
        }
        return rsvpID;
    }

    public List<Map<String, Object>> getUpcomingEvents() {
        return userRepository.getUpcomingEvents();
    }
}
