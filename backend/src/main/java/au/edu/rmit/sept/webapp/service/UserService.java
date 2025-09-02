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

    public void createEvent(String name, String date, String time, String desc, List<String> attendees, int organiserID) {
        userRepository.createEvent(name, date, time, desc, attendees, organiserID);
    }
}
