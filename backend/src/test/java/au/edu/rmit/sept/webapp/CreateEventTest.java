package au.edu.rmit.sept.webapp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.boot.CommandLineRunner;

import au.edu.rmit.sept.webapp.service.UserService;

import java.util.List;

@SpringBootApplication
public class CreateEventTest {
    public static void main(String[] args) {
        SpringApplication.run(CreateEventTest.class, args);
    }

    @Bean
    public CommandLineRunner dbCheck(UserService userService) {
        return args -> {
            userService.createEvent(
                "Test Event",
                "2025-09-07",
                "22:00",
                "This is a test event.",
                List.of("alice", "bob"),
                1
            );
            System.out.println("Event created successfully.");
        };
    }
}
