package com.adaptivelearning.progress;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;

@SpringBootApplication
@EntityScan(basePackages = {"com.adaptivelearning.models", "com.adaptivelearning.progress"})
public class ProgressTrackingApplication {

    public static void main(String[] args) {
        SpringApplication.run(ProgressTrackingApplication.class, args);
    }
}