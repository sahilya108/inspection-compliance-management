package com.example.inspectionmanagement;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class InspectionManagementApplication {

    public static void main(String[] args) {
        SpringApplication.run(InspectionManagementApplication.class, args);
    }
}


