package au.edu.rmit.sept.webapp;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
public class GetEventsByOrganiserTest {

        @Autowired
        private MockMvc mockMvc;

        @Autowired
        private JdbcTemplate jdbc;

        // positive test case
        @Test
        void shouldReturnEventsForValidOrganiser() throws Exception {
                // insert a test organiser + event
                String email = "organiser" + System.currentTimeMillis() + "@example.com";

                jdbc.update(
                                "INSERT INTO users (\"User_FirstName\", \"User_Surname\", \"User_Password\", \"User_Email\", \"User_Type\") VALUES (?, ?, ?, ?, ?)",
                                "Org", "Tester", "password", email, 1);

                Integer organiserId = jdbc.queryForObject(
                                "SELECT \"User_ID\" FROM users WHERE \"User_Email\" = ?", Integer.class, email);

                String eventName = "Organiser Event " + System.currentTimeMillis();
                jdbc.update(
                                "INSERT INTO events (\"Event_Name\", \"Event_StartDateTime\", \"Event_EndDateTime\", \"Event_Description\", \"Event_OrganiserID\", \"Event_Category\", \"Event_Keywords\", \"Event_Location\", \"Event_Capacity\") "
                                                +
                                                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
                                eventName,
                                System.currentTimeMillis() / 1000,
                                System.currentTimeMillis() / 1000 + 7200,
                                "Organiser test event", organiserId, "TestCat", "keyword", "Melbourne", 100);

                // Act & Assert
                mockMvc.perform(get("/api/events")
                                .param("organiserID", organiserId.toString())
                                .contentType(MediaType.APPLICATION_JSON))
                                .andExpect(status().isOk())
                                .andExpect(content().contentType("application/json"))
                                .andExpect(jsonPath("$").isArray())
                                .andExpect(jsonPath("$[0].Event_Name").value(eventName))
                                .andExpect(jsonPath("$[0].Event_OrganiserID").value(organiserId));

                // Cleanup
                jdbc.update("DELETE FROM events WHERE \"Event_OrganiserID\" = ?", organiserId);
                jdbc.update("DELETE FROM users WHERE \"User_ID\" = ?", organiserId);
        }

        // negative test case
        @Test
        void shouldReturnEmptyListForOrganiserWithNoEvents() throws Exception {
                // insert organiser without events
                String email = "emptyorg" + System.currentTimeMillis() + "@example.com";
                jdbc.update(
                                "INSERT INTO users (\"User_FirstName\", \"User_Surname\", \"User_Password\", \"User_Email\", \"User_Type\") VALUES (?, ?, ?, ?, ?)",
                                "Empty", "Org", "password", email, 1);

                Integer organiserId = jdbc.queryForObject(
                                "SELECT \"User_ID\" FROM users WHERE \"User_Email\" = ?", Integer.class, email);

                // Act & Assert
                mockMvc.perform(get("/api/events")
                                .param("organiserID", organiserId.toString()))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$").isArray())
                                .andExpect(jsonPath("$.length()").value(0));

                // Cleanup
                jdbc.update("DELETE FROM users WHERE \"User_ID\" = ?", organiserId);
        }

        // boundary test case
        @Test
        void shouldHandleInvalidOrganiserIdBoundary() throws Exception {
                // Negative organiserID
                mockMvc.perform(get("/api/events")
                                .param("organiserID", "-1"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$").isArray());

                // Zero organiserID
                mockMvc.perform(get("/api/events")
                                .param("organiserID", "0"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$").isArray());
        }
}
