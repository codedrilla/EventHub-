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
public class GetUserByIdTest {

        @Autowired
        private MockMvc mockMvc;

        @Autowired
        private JdbcTemplate jdbc;

        @Test
        void shouldReturnUserById_whenUserExists() throws Exception {
                // insert test user
                String email = "userbyid" + System.currentTimeMillis() + "@example.com";
                jdbc.update(
                                "INSERT INTO users (\"User_FirstName\", \"User_Surname\", \"User_Password\", \"User_Email\", \"User_Type\") VALUES (?, ?, ?, ?, ?)",
                                "Tom", "Tester", "password", email, 0);

                Integer userId = jdbc.queryForObject(
                                "SELECT \"User_ID\" FROM users WHERE \"User_Email\" = ?", Integer.class, email);

                // Act & Assert
                mockMvc.perform(get("/api/user/" + userId)
                                .contentType(MediaType.APPLICATION_JSON))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.id").value(userId))
                                .andExpect(jsonPath("$.email").value(email))
                                .andExpect(jsonPath("$.firstName").value("Tom"))
                                .andExpect(jsonPath("$.lastName").value("Tester"))
                                .andExpect(jsonPath("$.type").value(0));

                // Cleanup
                jdbc.update("DELETE FROM users WHERE \"User_ID\" = ?", userId);
        }

        @Test
        void shouldReturnNotFound_whenUserDoesNotExist() throws Exception {
                int fakeUserId = 999999;

                mockMvc.perform(get("/api/user/" + fakeUserId))
                                .andExpect(status().isNotFound())
                                .andExpect(jsonPath("$.error").value("USER NOT FOUND"));
        }

        @Test
        void shouldHandleInvalidUserIdBoundary() throws Exception {
                // Negative ID
                mockMvc.perform(get("/api/user/-1"))
                                .andExpect(status().isNotFound())
                                .andExpect(jsonPath("$.error").value("USER NOT FOUND"));

                // Zero ID (unlikely valid)
                mockMvc.perform(get("/api/user/0"))
                                .andExpect(status().isNotFound())
                                .andExpect(jsonPath("$.error").value("USER NOT FOUND"));
        }
}
