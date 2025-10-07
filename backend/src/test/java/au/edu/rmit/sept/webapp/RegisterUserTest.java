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
public class RegisterUserTest {

        @Autowired
        private MockMvc mockMvc;

        @Autowired
        private JdbcTemplate jdbc;

        // positive test case
        @Test
        void shouldRegisterNewUserSuccessfully() throws Exception {
                // Arrange
                String email = "newuser" + System.currentTimeMillis() + "@example.com";

                // Act & Assert
                mockMvc.perform(post("/api/register/user")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"firstname\":\"Alice\",\"lastname\":\"Smith\",\"email\":\"" + email
                                                + "\",\"password\":\"securepass\"}"))
                                .andExpect(status().isCreated())
                                .andExpect(jsonPath("$.email").value(email))
                                .andExpect(jsonPath("$.firstName").value("Alice"))
                                .andExpect(jsonPath("$.lastName").value("Smith"))
                                .andExpect(jsonPath("$.type").value(0));

                // Cleanup
                jdbc.update("DELETE FROM Users WHERE User_Email = ?", email);
        }

        // negative test case
        @Test
        void shouldFailWhenEmailAlreadyExists() throws Exception {
                // Arrange
                String email = "duplicate" + System.currentTimeMillis() + "@example.com";

                // Insert an existing user manually
                jdbc.update(
                                "INSERT INTO Users (User_FirstName, User_Surname, User_Password, User_Email, User_Type) VALUES (?, ?, ?, ?, ?)",
                                "Existing", "User", "password123", email, "regular");

                // Try to register again with same email
                mockMvc.perform(post("/api/register/user")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"firstname\":\"Existing\",\"lastname\":\"User\",\"email\":\"" + email
                                                + "\",\"password\":\"password123\"}"))
                                .andExpect(status().isConflict())
                                .andExpect(jsonPath("$.error").value("EMAIL_ALREADY_EXISTS"));

                // Cleanup
                jdbc.update("DELETE FROM Users WHERE User_Email = ?", email);
        }

        // boundary test case
        @Test
        void shouldRejectInvalidEmailFormat() throws Exception {
                mockMvc.perform(post("/api/register/user")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                                "{\"firstname\":\"Bob\",\"lastname\":\"Brown\",\"email\":\"invalid-email\",\"password\":\"pass\"}"))
                                .andExpect(status().is4xxClientError());
        }

        // boundary test case
        // @Test
        // void shouldHandleMissingFields() throws Exception {
        // // Missing password field
        // mockMvc.perform(post("/api/register/user")
        // .contentType(MediaType.APPLICATION_JSON)
        // .content("{\"firstname\":\"John\",\"lastname\":\"Doe\",\"email\":\"john@example.com\"}"))
        // .andExpect(status().is4xxClientError());

        // // Empty JSON body
        // mockMvc.perform(post("/api/register/user")
        // .contentType(MediaType.APPLICATION_JSON)
        // .content("{}"))
        // .andExpect(status().is4xxClientError());
        // }
}
