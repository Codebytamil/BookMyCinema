package com.BookMyCinema.BookMyCinema.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.Map;

// A simple "is the server up?" endpoint. Monitoring tools call this regularly.
@RestController
@RequestMapping("/api/health")
public class HealthController {

    @GetMapping
    public Map<String, Object> health() {
        return Map.of(
                "status", "UP",
                "service", "OnePeace",
                "time", LocalDateTime.now().toString()
        );
    }
}