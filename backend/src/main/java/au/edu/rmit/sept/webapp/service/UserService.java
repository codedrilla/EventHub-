package au.edu.rmit.sept.webapp.service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import au.edu.rmit.sept.webapp.repository.UserRepository;
import java.util.List;

@Service
public class UserService { //Business logic layer
    private final UserRepository userRepository;

    @Autowired
    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public void createEvent(String name, String startDate, String startTime, String endDate, String endTime, String desc, int organiserID, String category, List<String> keywords, String location) {
        userRepository.createEvent(name, startDate, startTime, endDate, endTime, desc, organiserID, category, keywords, location);
    }

    public void addAttendee(int userID, int eventID){
        userRepository.addAttendee(userID, eventID);
    }
}
