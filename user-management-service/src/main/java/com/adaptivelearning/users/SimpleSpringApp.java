package com.adaptivelearning.users;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@SpringBootApplication(exclude = {DataSourceAutoConfiguration.class, HibernateJpaAutoConfiguration.class})
@RestController
public class SimpleSpringApp {

    public static void main(String[] args) {
        System.out.println("Starting Simple Spring App...");
        System.out.println("Args: " + java.util.Arrays.toString(args));
        
        // Add shutdown hook to see if application is being shut down
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("Application is shutting down...");
        }));
        
        try {
            System.setProperty("spring.main.banner-mode", "console");
            System.setProperty("logging.level.org.springframework.boot", "DEBUG");
            SpringApplication app = new SpringApplication(SimpleSpringApp.class);
            app.run(args);
            System.out.println("Application started successfully!");
        } catch (Exception e) {
            System.err.println("Error starting application: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
    
    @GetMapping("/health")
    public String health() {
        return "OK";
    }
}