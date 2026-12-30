package com.example.studentcrud;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Starts the student directory, REST API and Actuator endpoints. */
@SpringBootApplication
public class StudentApplication {

    /** Launches the Spring application. */
    public static void main(String[] args) {
        SpringApplication.run(StudentApplication.class, args);
    }
}
