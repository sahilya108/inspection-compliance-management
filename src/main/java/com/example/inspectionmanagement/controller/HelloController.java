package com.example.inspectionmanagement.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HelloController {

    @GetMapping("/")
    public String home() {
        return "Inspection Management API is running!";
    }

    @GetMapping("/api/health")
    public String health() {
        return "UP";
    }
}
