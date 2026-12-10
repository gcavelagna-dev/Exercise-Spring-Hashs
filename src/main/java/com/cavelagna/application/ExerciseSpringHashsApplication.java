package com.cavelagna.application;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = "com.cavelagna")
@EntityScan("com.cavelagna.entity")
@EnableJpaRepositories("com.cavelagna.repository")
public class ExerciseSpringHashsApplication {
    public static void main(String[] args) {
        SpringApplication.run(ExerciseSpringHashsApplication.class, args);
    }
}

