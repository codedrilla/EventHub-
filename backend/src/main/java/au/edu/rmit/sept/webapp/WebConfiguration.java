package au.edu.rmit.sept.webapp;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfiguration {

    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/**")      // apply to all endpoints
                        .allowedOriginPatterns("*")    // allow any origin
                        .allowedMethods("*")    // allow all HTTP methods
                        .allowedHeaders("*");   // allow all headers
            }
        };
    }
}
