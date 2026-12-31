package com.notepersona;

import com.notepersona.config.AppProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

/** Starts the Spring Boot app. */
@SpringBootApplication
@EnableConfigurationProperties(AppProperties.class)
public class NotePersonaApplication {

    public static void main(String[] args) {
        SpringApplication.run(NotePersonaApplication.class, args);
    }
}
