package au.edu.rmit.sept.webapp;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@Rollback
class BanUserTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbc;

    @BeforeEach
    void cleanTables() {
        jdbc.execute("""
                    CREATE TABLE IF NOT EXISTS "Bans" (
                        Ban_ID SERIAL PRIMARY KEY,
                        Ban_Email TEXT NOT NULL
                    )
                """);
        jdbc.update("DELETE FROM \"Bans\"");
        jdbc.update("DELETE FROM RSVPs");
        jdbc.update("DELETE FROM Images");
        jdbc.update("DELETE FROM Events");
        jdbc.update("DELETE FROM Users");
    }

    @Test
    void shouldBanAndDeleteUserSuccessfully() throws Exception {
        // Insert a test user
        String email = "banuser" + System.currentTimeMillis() + "@example.com";
        jdbc.update(
                "INSERT INTO Users (\"User_FirstName\", \"User_Surname\", \"User_Password\", \"User_Email\", \"User_Type\") VALUES (?, ?, ?, ?, ?)",
                "Alice", "Smith", "pass123", email, 0);

        int userId = jdbc.queryForObject("""
                    SELECT "User_ID" FROM Users WHERE "User_Email" = ?
                """, Integer.class, email);

        // Perform DELETE request
        mockMvc.perform(delete("/api/user/ban/" + userId))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.message").value("User banned successfully"));

        // Confirm user was deleted and added to Bans table
        Integer countUsers = jdbc.queryForObject("""
                    SELECT COUNT(*) FROM "Users" WHERE "User_ID" = ?
                """, Integer.class, userId);
        Integer countBans = jdbc.queryForObject("""
                    SELECT COUNT(*) FROM "Bans" WHERE "Ban_Email" = ?
                """, Integer.class, email);

        assert countUsers != null && countUsers == 0;
        assert countBans != null && countBans == 1;
    }

    @Test
    void shouldReturnNotFoundWhenUserDoesNotExist() throws Exception {
        int fakeId = 999999;
        mockMvc.perform(delete("/api/user/ban/" + fakeId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("User not found or failed to ban"));
    }
}
