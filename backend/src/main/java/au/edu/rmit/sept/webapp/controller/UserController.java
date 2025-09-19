package au.edu.rmit.sept.webapp.controller;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import au.edu.rmit.sept.webapp.service.UserService;
import au.edu.rmit.sept.webapp.resources.AttendeeAddRequest;
import au.edu.rmit.sept.webapp.resources.EventCreateRequest;

@RestController
@RequestMapping("/api")
public class UserController { //Web layer (handles HTTP requests)
    @Autowired
    private UserService userService;

    @PostMapping("/create_event")
    public String createEvent(@RequestBody EventCreateRequest eventRequest) {
        userService.createEvent(
            eventRequest.getName(),
            eventRequest.getStartDate(),
            eventRequest.getStartTime(),
            eventRequest.getEndDate(),
            eventRequest.getEndTime(),
            eventRequest.getDesc(),
            eventRequest.getOrganiserID(),
            eventRequest.getCategory(),
            eventRequest.getKeywords(),
            eventRequest.getLocation()
        );

        return "Event created successfully!";
    }

    @PostMapping("/add_attendee")
    public String addAttendee(@RequestBody AttendeeAddRequest attendeeRequest) {
        userService.addAttendee(attendeeRequest.getUserID(), attendeeRequest.getEventID());
        return "Attendee added successfully!";
    }
}
