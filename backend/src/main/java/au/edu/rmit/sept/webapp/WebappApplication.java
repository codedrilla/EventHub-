package au.edu.rmit.sept.webapp;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.EnableScheduling;

// temporary change to test back end CI
@SpringBootApplication
@EnableScheduling
public class WebappApplication {

    public static void main(String[] args) { // Main Spring Boot entry point
        SpringApplication.run(WebappApplication.class, args);
    }

    @Bean
    public CommandLineRunner dbCheck(JdbcTemplate jdbc) {
        return args -> {
            //jdbc.execute("CREATE TABLE IF NOT EXISTS check_tbl(id INTEGER PRIMARY KEY, name TEXT)");
            //jdbc.update("INSERT INTO check_tbl(name) VALUES(?)", "ok");
            String name = jdbc.queryForObject("SELECT name FROM check_tbl WHERE id = 1", String.class);
            System.out.println("DB check row: " + name);
        };
    }

}
