package au.edu.rmit.sept.webapp;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import au.edu.rmit.sept.webapp.service.UserService;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class WebappApplicationTests {

	@Autowired
	private UserService userService;

	@Test
	void contextLoads() {
	}

	@Test
	void userServiceBeanShouldLoad() {
		// check if the UserService bean is correctly created and injected
		assertThat(userService).isNotNull();
	}
}
