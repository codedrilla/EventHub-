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
public class RegisterOrganiserTest {

        @Autowired
        private MockMvc mockMvc;

        @Autowired
        private JdbcTemplate jdbc;

        @Test
        void shouldRegisterOrganiserSuccessfully() throws Exception {
                // Arrange
                String email = "organiser" + System.currentTimeMillis() + "@example.com";

                // Act & Assert
                mockMvc.perform(post("/api/register/organiser")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"firstname\":\"Oliver\",\"lastname\":\"Brown\",\"email\":\"" + email
                                                + "\",\"password\":\"strongpass\"}"))
                                .andExpect(status().isCreated())
                                .andExpect(jsonPath("$.email").value(email))
                                .andExpect(jsonPath("$.firstName").value("Oliver"))
                                .andExpect(jsonPath("$.lastName").value("Brown"))
                                .andExpect(jsonPath("$.type").value(1));

                // Cleanup
                jdbc.update("DELETE FROM Users WHERE User_Email = ?", email);
        }

        @Test
        void shouldFailWhenEmailAlreadyExists() throws Exception {
                // Arrange
                String email = "existingorg" + System.currentTimeMillis() + "@example.com";
                jdbc.update(
                                "INSERT INTO Users (User_FirstName, User_Surname, User_Password, User_Email, User_Type) VALUES (?, ?, ?, ?, ?)",
                                "Existing", "Org", "password123", email, "organiser");

                // Act & Assert
                mockMvc.perform(post("/api/register/organiser")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"firstname\":\"Existing\",\"lastname\":\"Org\",\"email\":\"" + email
                                                + "\",\"password\":\"password123\"}"))
                                .andExpect(status().isConflict())
                                .andExpect(jsonPath("$.error").value("EMAIL_ALREADY_EXISTS"));

                // Cleanup
                jdbc.update("DELETE FROM Users WHERE User_Email = ?", email);
        }

        // @Test
        // void shouldHandleMissingFields() throws Exception {
        // // Missing password
        // mockMvc.perform(post("/api/register/organiser")
        // .contentType(MediaType.APPLICATION_JSON)
        // .content("{\"firstname\":\"Anna\",\"lastname\":\"Smith\",\"email\":\"anna@example.com\"}"))
        // .andExpect(status().is4xxClientError());

        // // Empty JSON
        // mockMvc.perform(post("/api/register/organiser")
        // .contentType(MediaType.APPLICATION_JSON)
        // .content("{}"))
        // .andExpect(status().is4xxClientError());
        // }

        @Test
        void shouldRejectInvalidEmailFormat() throws Exception {
                mockMvc.perform(post("/api/register/organiser")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                                "{\"firstname\":\"Lucy\",\"lastname\":\"King\",\"email\":\"not-an-email\",\"password\":\"pass\"}"))
                                .andExpect(status().is4xxClientError());
        }
}
