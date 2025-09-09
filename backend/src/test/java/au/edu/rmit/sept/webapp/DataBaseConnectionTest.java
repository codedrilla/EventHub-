package au.edu.rmit.sept.webapp;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.JdbcTest;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.assertj.core.api.Assertions.assertThat;

@JdbcTest
class DatabaseConnectionTest {

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void testDatabaseConnection() {
        // Simple query
        Integer result = jdbc.queryForObject("SELECT 1", Integer.class);

        assertThat(result).isEqualTo(1);
    }
}
