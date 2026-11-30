package com.codehub.platform;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;

/**
 * Entry point of the Code.Hub Skills and Certifications Platform API.
 * <p>
 * The default in-memory user is disabled: users come from the database (account package).
 */
@SpringBootApplication(exclude = UserDetailsServiceAutoConfiguration.class)
public class SkillsPlatformApplication {

    public static void main(String[] args) {
        SpringApplication.run(SkillsPlatformApplication.class, args);
    }
}
