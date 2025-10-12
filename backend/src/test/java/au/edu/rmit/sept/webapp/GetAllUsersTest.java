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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@Rollback
class GetAllUsersTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbc;

    @BeforeEach
    void cleanTables() {
        jdbc.update("DELETE FROM RSVPs");
        jdbc.update("DELETE FROM Images");
        jdbc.update("DELETE FROM Events");
        jdbc.update("DELETE FROM Users");
    }

    @Test
    void shouldReturnListOfUsersSuccessfully() throws Exception {
        // Insert sample users
        jdbc.update(
                "INSERT INTO Users (\"User_FirstName\", \"User_Surname\", \"User_Password\", \"User_Email\", \"User_Type\") VALUES (?, ?, ?, ?, ?)",
                "Alice", "Smith", "pass123", "alice@example.com", 0);
        jdbc.update(
                "INSERT INTO Users (\"User_FirstName\", \"User_Surname\", \"User_Password\", \"User_Email\", \"User_Type\") VALUES (?, ?, ?, ?, ?)",
                "Bob", "Johnson", "secure", "bob@example.com", 1);

        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0].email").value("alice@example.com"))
                .andExpect(jsonPath("$[1].email").value("bob@example.com"))
                .andExpect(jsonPath("$[0].password").exists())
                .andExpect(jsonPath("$[1].type").value(1));
    }

    @Test
    void shouldReturnNotFoundWhenNoUsersExist() throws Exception {
        mockMvc.perform(get("/api/users"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$[0].error").value("NO USERS FOUND"));
    }
}
