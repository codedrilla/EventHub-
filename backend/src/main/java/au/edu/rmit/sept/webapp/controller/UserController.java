package au.edu.rmit.sept.webapp.controller;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;
import au.edu.rmit.sept.webapp.service.UserService;
import au.edu.rmit.sept.webapp.controller.EventCreateRequest;

@RestController
@RequestMapping("/api")
public class UserController { //Web layer (handles HTTP requests)
    @Autowired
    private UserService userService;

    @PostMapping("/create_event")
    public String createEvent(@RequestBody EventCreateRequest eventRequest) {
        userService.createEvent(
            eventRequest.getName(),
            eventRequest.getDate(),
            eventRequest.getTime(),
            eventRequest.getDesc(),
            eventRequest.getAttendees(),
            eventRequest.getOrganiserID()
        );

        return "Event created successfully!";
    }
}
