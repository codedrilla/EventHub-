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
public class LoginUserTest {

        @Autowired
        private MockMvc mockMvc;

        @Autowired
        private JdbcTemplate jdbc;

        // positive test case
        @Test
        void shouldLoginSuccessfully_withValidCredentials() throws Exception {
                // create a test user
                String email = "loginuser" + System.currentTimeMillis() + "@example.com";
                String password = "securepass123";

                jdbc.update(
                                "INSERT INTO \"users\" (\"User_FirstName\", \"User_Surname\", \"User_Password\", \"User_Email\", \"User_Type\") "
                                                +
                                                "VALUES (?, ?, ?, ?, ?)",
                                "Test", "Login", password, email, 0);

                // Act & Assert
                mockMvc.perform(post("/api/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"email\":\"" + email + "\",\"password\":\"" + password + "\"}"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.email").value(email))
                                .andExpect(jsonPath("$.firstName").value("Test"))
                                .andExpect(jsonPath("$.lastName").value("Login"))
                                .andExpect(jsonPath("$.type").value(0));

                // Cleanup
                jdbc.update("DELETE FROM \"users\" WHERE \"User_Email\" = ?", email);
        }

        // negative test case
        @Test
        void shouldFailLogin_withInvalidCredentials() throws Exception {
                // create a test user
                String email = "invaliduser" + System.currentTimeMillis() + "@example.com";
                jdbc.update(
                                "INSERT INTO \"users\" (\"User_FirstName\", \"User_Surname\", \"User_Password\", \"User_Email\", \"User_Type\") "
                                                +
                                                "VALUES (?, ?, ?, ?, ?)",
                                "Test", "Invalid", "correctpassword", email, 0);

                // Wrong password
                mockMvc.perform(post("/api/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"email\":\"" + email + "\",\"password\":\"wrongpassword\"}"))
                                .andExpect(status().isNotFound())
                                .andExpect(jsonPath("$.error").value("INVALID_CREDENTIALS"));

                // Cleanup
                jdbc.update("DELETE FROM \"users\" WHERE \"User_Email\" = ?", email);
        }

        // boundary test case
        @Test
        void shouldHandleEmptyCredentials_gracefully() throws Exception {
                // Missing fields
                mockMvc.perform(post("/api/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{}"))
                                .andExpect(status().is4xxClientError());

                // Empty string fields
                mockMvc.perform(post("/api/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"email\":\"\",\"password\":\"\"}"))
                                .andExpect(status().is4xxClientError());
        }

        // boundary test case
        @Test
        void shouldReturnNotFound_forNonexistentUser() throws Exception {
                mockMvc.perform(post("/api/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("{\"email\":\"nouser@example.com\",\"password\":\"password\"}"))
                                .andExpect(status().isNotFound())
                                .andExpect(jsonPath("$.error").value("INVALID_CREDENTIALS"));
        }
}
