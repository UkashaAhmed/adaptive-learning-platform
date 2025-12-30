package com.adaptivelearning.content;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.mongodb.config.EnableMongoAuditing;

@SpringBootApplication
@EnableMongoAuditing
@EntityScan(basePackages = "com.adaptivelearning.models")
public class LearningContentApplication {

    public static void main(String[] args) {
        SpringApplication.run(LearningContentApplication.class, args);
    }
}