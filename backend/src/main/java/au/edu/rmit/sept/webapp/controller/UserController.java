package au.edu.rmit.sept.webapp.controller;
import java.net.URI;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import au.edu.rmit.sept.webapp.service.UserService;
import au.edu.rmit.sept.webapp.service.EmailService;
import au.edu.rmit.sept.webapp.model.RSVPDTO;
import au.edu.rmit.sept.webapp.model.UserDTO;
import au.edu.rmit.sept.webapp.model.UserResponseDTO;
import au.edu.rmit.sept.webapp.repository.UserRepository;
import au.edu.rmit.sept.webapp.model.EventDTO;
import au.edu.rmit.sept.webapp.model.FeedbackDTO;
import au.edu.rmit.sept.webapp.model.LoginDTO;
import au.edu.rmit.sept.webapp.model.EventReturnDTO;

import org.springframework.web.bind.annotation.RequestParam;

@RestController
@RequestMapping("/api")
public class UserController { //Web layer (handles HTTP requests)
    @Autowired
    private UserService userService;

    @Autowired
    private EmailService emailService;

    @PostMapping("/events/create")
    public ResponseEntity<Map<String, Object>> createEvent(@RequestBody EventDTO eventRequest) {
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
    public ResponseEntity<Map<String, Object>> deleteEvent(@PathVariable("id") int ID) {
        if (userService.deleteEvent(ID)) {
            return ResponseEntity
                    .status(HttpStatus.OK)
                    .body(Map.of("success", "SUCCESSFULLY DELETED EVENT"));
        }
        return ResponseEntity
                .status(HttpStatus.NOT_MODIFIED)
                .body(Map.of("error", "FAILED TO DELETE EVENT"));
    }

    @DeleteMapping("/user/delete/{id}")
    public ResponseEntity<Map<String, Object>> deleteUser(@PathVariable("id") int ID) {
        if (userService.deleteUser(ID)) {
            return ResponseEntity
                    .status(HttpStatus.OK)
                    .body(Map.of("success", "SUCCESSFULLY DELETED User"));
        }
        return ResponseEntity
                .status(HttpStatus.NOT_MODIFIED)
                .body(Map.of("error", "FAILED TO DELETE User"));
    }

    @PostMapping("/event/gallery/upload")
    public ResponseEntity<Map<String, Object>> uploadEventImage(
            @RequestParam("Event_ID") int eventID,
            @RequestParam("Event_Image") MultipartFile file) {

        try {
            userService.uploadEventImage(eventID, file);
            return ResponseEntity
                    .status(HttpStatus.OK)
                    .body(Map.of("success", "Image uploaded successfully"));
        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/event/gallery/images/{id}")
    public ResponseEntity<?> getEventImageIDs(@PathVariable("id") int eventID) {
        List<Integer> imageList = userService.getEventImageIDs(eventID);
        if (imageList == null) {
            return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", "FAILED TO RETRIEVE EVENT IMAGES"));
        }
        if (imageList.size() < 1) {
            return ResponseEntity
                .status(HttpStatus.NO_CONTENT)
                .body(Map.of("error", "NO IMAGES FOR THE PROVIDED EVENT"));
        }
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(imageList);   
    }

    @GetMapping("/images/{id}")
    public ResponseEntity<?> getImageData(@PathVariable("id") int imageID) {
        try {
            byte[] data = userService.getImageData(imageID);
            if (data == null || data.length == 0) {
                return ResponseEntity
                        .status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "NO IMAGE FOUND WITH THE GIVEN ID"));
            }
            return ResponseEntity
                    .status(HttpStatus.OK)
                    .contentType(MediaType.IMAGE_JPEG)
                    .body(data);
        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "AN ERROR OCCURED WHEN ACCESSING DATABASE"));
        }
    }

    @PostMapping("/rsvp/create")
    public ResponseEntity<Map<String, Object>> addAttendee(@RequestBody RSVPDTO attendeeRequest) {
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

                Map<String, Object> emailMap = userService.getEmailByID(attendeeRequest.getUserID());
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
        return ResponseEntity.ok(events);
    }

    @PostMapping("/rsvp/check")
    public ResponseEntity<Boolean> checkRSVP(@RequestBody RSVPDTO rsvpCheckRequest) {
        boolean hasRSVP = userService.checkRSVP(rsvpCheckRequest.getUserID(), rsvpCheckRequest.getEventID());
        return ResponseEntity.ok(hasRSVP);
    }

    @GetMapping("/event")
    public ResponseEntity<?> getEventByID(@RequestParam("id") int eventID) {
        Map<String, Object> event = userService.getEventByID(eventID);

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

    @GetMapping("/event/list")
    public ResponseEntity<?> getListOfEvents(@RequestParam("ids") List<Integer> eventIDs) {
        List<Map<String,Object>> events = new java.util.ArrayList<>();
        for (Integer ID : eventIDs) {
            Map<String, Object> event = userService.getEventByID(ID);
            events.add(event);
            if (ID < 0) {
                return ResponseEntity
                        .status(HttpStatus.BAD_REQUEST)
                        .body(Map.of("error", "INVALID EVENT ID IN LIST"));
            }
        }
        if (events == null || events.isEmpty()) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "NO EVENTS FOUND"));
        }
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(events);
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
    public ResponseEntity<?> registerUser(@RequestBody UserDTO registerRequest) {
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
            case -4:
                return ResponseEntity
                    .status(HttpStatus.NOT_ACCEPTABLE)
                    .body(Map.of("error", "THIS EMAIL HAS BEEN BANNED"));
            case -5:
                return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "DATABASE_ERROR_WHEN_CHECKING_BANNED_EMAIL"));
            default:
                UserResponseDTO response = new UserResponseDTO(userID, registerRequest.getEmail(), registerRequest.getFirstname(), registerRequest.getLastname(), 0);
                
                return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(response);
        }
        
    }

    @GetMapping("/user/{id}")
    public ResponseEntity<?> getUserByID(@PathVariable("id") int userID) {
        Map<String, Object> user = userService.getUserByID(userID);
        if (user == null){
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "USER NOT FOUND"));
        }
        UserResponseDTO response = new UserResponseDTO(userID, (String)user.get("User_Email"), (String)user.get("User_FirstName"), (String)user.get("User_Surname"), (int)user.get("User_Type"));

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(response);
    }

    @GetMapping("/user/list")
    public ResponseEntity<?> getListOfUsers(@RequestParam("ids") List<Integer> userIDs) {
        List<UserResponseDTO> usersList = new java.util.ArrayList<>();
        for (int ID : userIDs) {
            Map<String, Object> user = userService.getUserByID(ID);
            usersList.add(new UserResponseDTO(ID, (String)user.get("User_Email"), (String)user.get("User_FirstName"), (String)user.get("User_Surname"), (int)user.get("User_Type")));
        }
        if (usersList == null || usersList.isEmpty()) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(List.of(Map.of("error", "NO USERS FOUND")));
        }
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(usersList);
    }


    @GetMapping("/users")
    public ResponseEntity<?> getAllUsers() { //admin only function, need to return sensitive fields
        List<Map<String, Object>> users = userService.getAllUsers();
        if (users == null || users.isEmpty()) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(List.of(Map.of("error", "NO USERS FOUND")));
        }
        
        List<UserDTO> userDTOs = users.stream().map(user ->
            new UserDTO(
                (int) user.get("User_ID"),
                (String) user.get("User_FirstName"),
                (String) user.get("User_Surname"),
                (String) user.get("User_Email"),
                (String) user.get("User_Password"),
                (int) user.get("User_Type")
            )
        ).toList();

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(userDTOs);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginDTO loginRequest) {
        Map<String, Object> user = userService.login(
            loginRequest.getEmail(),
            loginRequest.getPassword()
        );

        if (user != null && !user.isEmpty()) {
            UserResponseDTO response = new UserResponseDTO((int)user.get("User_ID"), (String)user.get("User_Email"), (String)user.get("User_FirstName"), (String)user.get("User_Surname"), (int)user.get("User_Type"));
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
    public ResponseEntity<?> registerOrganiser(@RequestBody UserDTO registerRequest) {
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
            case -4:
                return ResponseEntity
                    .status(HttpStatus.NOT_ACCEPTABLE)
                    .body(Map.of("error", "THIS EMAIL HAS BEEN BANNED"));
            case -5:
                return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "DATABASE_ERROR_WHEN_CHECKING_BANNED_EMAIL"));
            default:
                UserResponseDTO response = new UserResponseDTO(userID, registerRequest.getEmail(), registerRequest.getFirstname(), registerRequest.getLastname(), 1);
                
                return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(response);
        }
        
    }


    @PostMapping("/feedback")
    public ResponseEntity<?> submitFeedback(@RequestBody FeedbackDTO feedbackRequest) {
        try {
            boolean success = userService.submitFeedback(
                feedbackRequest.getFeedbackEvent(),
                feedbackRequest.getFeedbackRating(),
                feedbackRequest.getFeedbackComment(),
                feedbackRequest.getFeedbackUser()
            );
            if (success) {
                return ResponseEntity
                    .status(HttpStatus.OK)
                    .body(Map.of("success", "FEEDBACK SUBMITTED"));
            } else {
                return ResponseEntity
                    .status(HttpStatus.NOT_ACCEPTABLE)
                    .body(Map.of("error", "INVALID_FEEDBACK_DATA"));
            }
        } catch (Exception e) {
            return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "FAILED_TO_SUBMIT_FEEDBACK"));
        }
    }

    @GetMapping("/event/feedback/{id}")
    public ResponseEntity<?> getEventFeedback(@PathVariable("id") int eventID) {
        List<Map<String, Object>> feedbackList = userService.getEventFeedback(eventID);
        if (feedbackList == null) {
            return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(Map.of("error", "FAILED TO RETRIEVE EVENT FEEDBACK"));
        }
        if (feedbackList.size() < 1) {
            return ResponseEntity
                .status(HttpStatus.NO_CONTENT)
                .body(Map.of("error", "NO FEEDBACK FOR THE PROVIDED EVENT"));
        }
        List<FeedbackDTO> feedbackDTOs = feedbackList.stream().map(feedback ->
            new FeedbackDTO(
                (int) feedback.get("Feedback_ID"),
                (int) feedback.get("Feedback_Event"),
                ((Number) feedback.get("Feedback_Rating")).shortValue(),
                (String) feedback.get("Feedback_Comment"),
                (int) feedback.get("Feedback_User")
            )
        ).toList();
        return ResponseEntity
                .status(HttpStatus.OK)
                .body(feedbackDTOs);   
    }


    @PutMapping("/event/edit/{id}")
    public ResponseEntity<Map<String, Object>> editEvent(@PathVariable("id") int eventID, @RequestBody EventDTO eventRequest) {
        boolean updated = userService.updateEvent(
            eventID,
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
                        "id", eventID,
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
        @RequestParam("id") int userID) {
        
        List<Map<String, Object>> events = userService.getEventRecommendationList(userID);
        if (events == null || events.isEmpty()) {
            System.err.println("No recommedations");
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(events);
    }


    @DeleteMapping("/user/ban/{id}")
    public ResponseEntity<?> banUser(@PathVariable("id") int userID) {
        boolean banned = userService.banUser(userID);
        if (banned) {
            try {
                this.deleteUser(userID);
            } catch (Exception e) {
                return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "User banned but failed to delete user data"));
            }
            return ResponseEntity
                    .status(HttpStatus.OK)
                    .body(Map.of("message", "User banned successfully"));
        } else {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "User not found or failed to ban"));
        }
    }

}
