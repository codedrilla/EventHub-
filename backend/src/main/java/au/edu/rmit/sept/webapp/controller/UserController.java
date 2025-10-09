package au.edu.rmit.sept.webapp.controller;
import java.net.URI;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import au.edu.rmit.sept.webapp.service.UserService;
import au.edu.rmit.sept.webapp.service.EmailService;
import au.edu.rmit.sept.webapp.resources.AttendeeAddRequest;
import au.edu.rmit.sept.webapp.resources.EventCreateRequest;
import au.edu.rmit.sept.webapp.resources.LoginRequest;

import org.springframework.web.bind.annotation.RequestParam;
import au.edu.rmit.sept.webapp.resources.RSVPCheckRequest;
import au.edu.rmit.sept.webapp.resources.RegisterRequest;

@RestController
@RequestMapping("/api")
public class UserController { //Web layer (handles HTTP requests)
    @Autowired
    private UserService userService;

    @Autowired
    private EmailService emailService;

    @PostMapping("/events/create")
    public ResponseEntity<Map<String, Object>> createEvent(@RequestBody EventCreateRequest eventRequest) {
        int eventID = userService.createEvent(
            eventRequest.getName(),
            eventRequest.getStartDate(),
            eventRequest.getStartTime(),
            eventRequest.getEndDate(),
            eventRequest.getEndTime(),
            eventRequest.getDesc(),
            eventRequest.getOrganiserID(),
            eventRequest.getCategory(),
            eventRequest.getKeywords(),
            eventRequest.getLocation(),
            eventRequest.getCapacity()
        );

        if (eventID >= 0) {
            Map<String, Object> response = new HashMap<>();
            response.put("id", eventID);
            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(response);
        } else {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to create event"));
        }
    }


    @DeleteMapping("/event/delete/{id}")
    public ResponseEntity<Map<String, Object>> deleteEvent(@PathVariable("id") int id) {
        if (userService.deleteEvent(id)) {
            return ResponseEntity
                    .status(HttpStatus.OK)
                    .body(Map.of("success", "SUCCESSFULLY DELETED EVENT"));
        }
        return ResponseEntity
                .status(HttpStatus.NOT_MODIFIED)
                .body(Map.of("error", "FAILED TO DELETE EVENT"));
    }

    @DeleteMapping("/user/delete/{id}")
    public ResponseEntity<Map<String, Object>> deleteUser(@PathVariable("id") int id) {
        if (userService.deleteUser(id)) {
            return ResponseEntity
                    .status(HttpStatus.OK)
                    .body(Map.of("success", "SUCCESSFULLY DELETED User"));
        }
        return ResponseEntity
                .status(HttpStatus.NOT_MODIFIED)
                .body(Map.of("error", "FAILED TO DELETE User"));
    }



    @PostMapping("/rsvp/create")
    public ResponseEntity<Map<String, Object>> addAttendee(@RequestBody AttendeeAddRequest attendeeRequest) {
        int rsvpID = userService.addAttendee(attendeeRequest.getUserID(), attendeeRequest.getEventID());
        switch (rsvpID) {
            case -1:
                return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "FAILED_TO_ADD_RSVP"));
            case -2:
                return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "USER_NOT_FOUND"));
            case -3:
                return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body(Map.of("error", "ALREADY_RSVPED"));
            case -4:
                return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "DATABASE_ERROR_WHEN_CHECKING_USER"));
            case -5:
                return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "DATABASE_ERROR_WHEN_CHECKING_RSVP"));
            default:
                Map<String, Object> response = new HashMap<>();
                response.put("id", rsvpID);

                Map<String, Object> emailMap = userService.getEmailById(attendeeRequest.getUserID());
                String userEmail = null;
                
                if (emailMap != null) {
                    userEmail = (String) emailMap.get("User_Email");
                    emailService.sendRSVPConfirmation(
                    userEmail,
                    "RSVP Confirmation",
                    "Thanks for confirming your RSVP!"
                );}                
                
                return ResponseEntity
                        .status(HttpStatus.CREATED)
                        .body(response);
        }
    }

    @GetMapping("/events/upcoming")
    public ResponseEntity<List<Map<String, Object>>> getUpcomingEvents() {
        List<Map<String, Object>> events = userService.getUpcomingEvents();
        System.out.println(events);
        return ResponseEntity.ok(events);
    }

    @PostMapping("/rsvp/check")
    public ResponseEntity<Boolean> checkRSVP(@RequestBody RSVPCheckRequest rsvpCheckRequest) {
        boolean hasRSVP = userService.checkRSVP(rsvpCheckRequest.getUserID(), rsvpCheckRequest.getEventID());
        return ResponseEntity.ok(hasRSVP);
    }

    @GetMapping("/event")
    public ResponseEntity<?> getEventById(@RequestParam("id") int eventId) {
        Map<String, Object> event = userService.getEventById(eventId);

        if (event != null && !event.isEmpty()) {
            return ResponseEntity
                    .status(HttpStatus.OK)
                    .body(event);
        } else {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Event not found"));
        }
    }

    @GetMapping("/rsvp/user/{id}") 
        public ResponseEntity<Map<String, Object>> getUserRSVPs(@PathVariable("id") int userID) {
            Map<String, Object> result = userService.getUserRSVPs(userID);
            if (result == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "User not found or no RSVPs"));
            }
            return ResponseEntity
                    .status(HttpStatus.OK)
                    .body(result);
        }
    
    @GetMapping("/rsvp/event/{id}") 
        public ResponseEntity<Map<String, Object>> getEventRSVPs(@PathVariable("id") int eventID) {
            Map<String, Object> result = userService.getEventRSVPs(eventID);
            if (result == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Event not found or no RSVPs"));
            }
            return ResponseEntity
                    .status(HttpStatus.OK)
                    .body(result);
        }

    @PostMapping("/register/user")
    public ResponseEntity<Map<String, Object>> registerUser(@RequestBody RegisterRequest registerRequest) {
        int userID = userService.registerUser(
            registerRequest.getFirstname(),
            registerRequest.getLastname(),
            registerRequest.getEmail(),
            registerRequest.getPassword()
        );
        switch (userID) {
            case -1:
                return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body(Map.of("error", "EMAIL_ALREADY_EXISTS"));
            case -2:
                return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "DATABASE_ERROR_WHEN_CHECKING_EMAIL"));
            case -3:
                return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "FAILED_TO_REGISTER_USER"));
            default:
                Map<String, Object> response = new HashMap<>();
                response.put("id", userID);
                response.put("email", registerRequest.getEmail());
                response.put("firstName", registerRequest.getFirstname());
                response.put("lastName", registerRequest.getLastname());
                response.put("type", 0);
                
                return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(response);
        }
        
    }

    @GetMapping("/user/{id}")
    public ResponseEntity<Map<String, Object>> getUserByID(@PathVariable("id") int userID) {
        Map<String, Object> user = userService.getUserByID(userID);
        if (user == null){
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "USER NOT FOUND"));
        }
        Map<String, Object> response = new HashMap<>();
        response.put("id", userID);
        response.put("email", user.get("User_Email"));
        response.put("firstName", user.get("User_FirstName"));
        response.put("lastName", user.get("User_Surname"));
        response.put("type", user.get("User_Type"));

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(response);
    }


    @GetMapping("/users")
    public ResponseEntity<List<Map<String, Object>>> getAllUsers() {
        List<Map<String, Object>> users = userService.getAllUsers();
        if (users == null || users.isEmpty()) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(List.of(Map.of("error", "NO USERS FOUND")));
        }
        
        List<Map<String, Object>> formattedUsers = users.stream().map(user -> {
            Map<String, Object> userMap = new HashMap<>();
                userMap.put("id", user.get("User_ID"));
                userMap.put("email", user.get("User_Email"));
                userMap.put("firstName", user.get("User_FirstName"));
                userMap.put("lastName", user.get("User_Surname"));
                userMap.put("password", user.get("User_Password"));
                userMap.put("type", user.get("User_Type"));
                return userMap;
            }).toList();

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(formattedUsers);
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody LoginRequest loginRequest) {
        Map<String, Object> user = userService.login(
            loginRequest.getEmail(),
            loginRequest.getPassword()
        );

        if (user != null && !user.isEmpty()) {
            Map<String, Object> response = new HashMap<>();
            response.put("id", user.get("User_ID"));
            response.put("email", user.get("User_Email"));
            response.put("firstName", user.get("User_FirstName"));
            response.put("lastName", user.get("User_Surname"));
            response.put("type", user.get("User_Type"));
            return ResponseEntity
                    .status(HttpStatus.OK)
                    .body(response);
        } else {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "INVALID_CREDENTIALS"));
        }
    }



    @PostMapping("/register/organiser")
    public ResponseEntity<Map<String, Object>> registerOrganiser(@RequestBody RegisterRequest registerRequest) {
        int userID = userService.registerOrganiser(
            registerRequest.getFirstname(),
            registerRequest.getLastname(),
            registerRequest.getEmail(),
            registerRequest.getPassword()
        );
        switch (userID) {
            case -1:
                return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body(Map.of("error", "EMAIL_ALREADY_EXISTS"));
            case -2:
                return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "DATABASE_ERROR_WHEN_CHECKING_EMAIL"));
            case -3:
                return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "FAILED_TO_REGISTER_USER"));
            default:
                Map<String, Object> response = new HashMap<>();
                response.put("id", userID);
                response.put("email", registerRequest.getEmail());
                response.put("firstName", registerRequest.getFirstname());
                response.put("lastName", registerRequest.getLastname());
                response.put("type", 1);
                
                return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(response);
        }
        
    }





    @PutMapping("/event/edit/{id}")
    public ResponseEntity<Map<String, Object>> editEvent(@PathVariable("id") int eventId, @RequestBody EventCreateRequest eventRequest) {
        boolean updated = userService.updateEvent(
            eventId,
            eventRequest.getName(),
            eventRequest.getStartDate(),
            eventRequest.getStartTime(),
            eventRequest.getEndDate(),
            eventRequest.getEndTime(),
            eventRequest.getDesc(),
            eventRequest.getCategory(),
            eventRequest.getKeywords(),
            eventRequest.getLocation(),
            eventRequest.getCapacity()
        );
        if (updated) {
            return ResponseEntity
                    .status(HttpStatus.OK)
                    .body(Map.of(
                        "id", eventId,
                        "message", "Event updated successfully"
                    ));
        } else {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Event not found or failed to update"));
        }
    }
    
    @GetMapping("/events")
    public ResponseEntity<List<Map<String,Object>>> getEventsByOrganiser(@RequestParam("organiserID") int organiserID) {
        List<Map<String, Object>> events = userService.getEventsByOrganiser(organiserID);
        return ResponseEntity
            .status(HttpStatus.OK)
            .body(events);
    }
    
    @GetMapping("/event/recommendations")
    public ResponseEntity<List<Map<String, Object>>> getEventRecommendations(
        @RequestParam("id") int userId) {
        
        List<Map<String, Object>> events = userService.getEventRecommendationList(userId);
        if (events == null || events.isEmpty()) {
            System.err.println("No recommedations");
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(events);
    }
}
