package au.edu.rmit.sept.webapp;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class DeleteUserTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void shouldDeleteUserSuccessfully() throws Exception {
        // Insert a temporary user for deletion
        String email = "temp" + System.currentTimeMillis() + "@example.com";
        jdbc.update(
                "INSERT INTO Users (\"User_FirstName\", \"User_Surname\", \"User_Password\", \"User_Email\", \"User_Type\") VALUES (?, ?, ?, ?, ?)",
                "Temp", "User", "password", email, 0);

        // Retrieve the generated user ID
        int userId = jdbc.queryForObject(
                "SELECT \"User_ID\" FROM Users WHERE \"User_Email\" = ?",
                Integer.class,
                email);

        // Perform DELETE request
        mockMvc.perform(delete("/api/user/delete/" + userId)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value("SUCCESSFULLY DELETED User"));

        // Ensure user is removed
        Integer count = jdbc.queryForObject(
                "SELECT COUNT(*) FROM Users WHERE \"User_ID\" = ?",
                Integer.class,
                userId);
        assert (count == 0);
    }

    @Test
    void shouldReturnNotModifiedWhenUserDoesNotExist() throws Exception {
        int nonExistingId = 999999;

        mockMvc.perform(delete("/api/user/delete/" + nonExistingId)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotModified())
                .andExpect(jsonPath("$.error").value("FAILED TO DELETE User"));
    }
}
