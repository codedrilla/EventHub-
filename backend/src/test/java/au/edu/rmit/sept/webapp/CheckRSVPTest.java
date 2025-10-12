package au.edu.rmit.sept.webapp;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class CheckRSVPTest {

        @Autowired
        private MockMvc mockMvc;

        @Autowired
        private JdbcTemplate jdbc;

        // positive test case
        @Test
        void shouldReturnTrue_whenUserHasRsvped() throws Exception {
                String uniqueEmail = "rsvpcheck" + System.currentTimeMillis() + "@example.com";
                long id = System.currentTimeMillis() % 100000;

                jdbc.update(
                                "INSERT INTO users (\"User_ID\", \"User_FirstName\", \"User_Surname\", \"User_Password\", \"User_Email\", \"User_Type\") VALUES (?, ?, ?, ?, ?, ?)",
                                id, "John", "Doe", "pass", uniqueEmail, 0);

                Integer userId = jdbc.queryForObject(
                                "SELECT \"User_ID\" FROM users WHERE \"User_Email\" = ?",
                                Integer.class,
                                uniqueEmail);

                String eventName = "RSVP Check Event " + System.currentTimeMillis();
                jdbc.update(
                                "INSERT INTO events (\"Event_Name\", \"Event_StartDateTime\", \"Event_EndDateTime\", \"Event_Description\", \"Event_OrganiserID\", \"Event_Category\", \"Event_Keywords\", \"Event_Location\", \"Event_Capacity\") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
                                eventName,
                                System.currentTimeMillis() / 1000,
                                System.currentTimeMillis() / 1000 + 3600,
                                "Testing RSVP Check", userId, "Category", "Keyword", "Location", 20);

                Integer eventId = jdbc.queryForObject(
                                "SELECT \"Event_ID\" FROM events WHERE \"Event_Name\" = ?",
                                Integer.class,
                                eventName);

                jdbc.update(
                                "INSERT INTO rsvps (\"RSVP_Attendee\", \"RSVP_Event\") VALUES (?, ?)",
                                userId, eventId);

                mockMvc.perform(post("/api/rsvp/check")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"userID\": " + userId + ", \"eventID\": " + eventId + "}"))
                                .andExpect(status().isOk())
                                .andExpect(content().string("true"));

                jdbc.update("DELETE FROM rsvps WHERE \"RSVP_Attendee\" = ? AND \"RSVP_Event\" = ?", userId, eventId);
                jdbc.update("DELETE FROM events WHERE \"Event_ID\" = ?", eventId);
                jdbc.update("DELETE FROM users WHERE \"User_ID\" = ?", userId);
        }

        // negative test case
        @Test
        void shouldReturnFalse_whenUserHasNotRsvped() throws Exception {
                String uniqueEmail = "notrsvp" + System.currentTimeMillis() + "@example.com";
                long id = System.currentTimeMillis() % 100000;

                jdbc.update(
                                "INSERT INTO users (\"User_ID\", \"User_FirstName\", \"User_Surname\", \"User_Password\", \"User_Email\", \"User_Type\") VALUES (?, ?, ?, ?, ?, ?)",
                                id, "Jane", "Smith", "pass", uniqueEmail, 0);

                Integer userId = jdbc.queryForObject(
                                "SELECT \"User_ID\" FROM users WHERE \"User_Email\" = ?",
                                Integer.class,
                                uniqueEmail);

                String eventName = "Not RSVPed Event " + System.currentTimeMillis();
                jdbc.update(
                                "INSERT INTO events (\"Event_Name\", \"Event_StartDateTime\", \"Event_EndDateTime\", \"Event_Description\", \"Event_OrganiserID\", \"Event_Category\", \"Event_Keywords\", \"Event_Location\", \"Event_Capacity\") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
                                eventName,
                                System.currentTimeMillis() / 1000,
                                System.currentTimeMillis() / 1000 + 3600,
                                "No RSVP for this test", userId, "Category", "Keyword", "Location", 20);

                Integer eventId = jdbc.queryForObject(
                                "SELECT \"Event_ID\" FROM events WHERE \"Event_Name\" = ?",
                                Integer.class,
                                eventName);

                mockMvc.perform(post("/api/rsvp/check")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"userID\": " + userId + ", \"eventID\": " + eventId + "}"))
                                .andExpect(status().isOk())
                                .andExpect(content().string("false"));

                jdbc.update("DELETE FROM events WHERE \"Event_ID\" = ?", eventId);
                jdbc.update("DELETE FROM users WHERE \"User_ID\" = ?", userId);
        }

        // boundary test case
        @Test
        void shouldReturnFalse_whenIdsAreInvalidOrNegative() throws Exception {
                mockMvc.perform(post("/api/rsvp/check")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"userID\": -1, \"eventID\": -5}"))
                                .andExpect(status().isOk())
                                .andExpect(content().string("false"));

                mockMvc.perform(post("/api/rsvp/check")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"userID\": 0, \"eventID\": 0}"))
                                .andExpect(status().isOk())
                                .andExpect(content().string("false"));

                mockMvc.perform(post("/api/rsvp/check")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"userID\": 999999999, \"eventID\": 888888888}"))
                                .andExpect(status().isOk())
                                .andExpect(content().string("false"));
        }
}
