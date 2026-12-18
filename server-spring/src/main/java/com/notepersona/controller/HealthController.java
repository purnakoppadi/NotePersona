package com.notepersona.controller;

import com.notepersona.config.AppProperties;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/health")
public class HealthController {

    private final AppProperties properties;

    public HealthController(AppProperties properties) {
        this.properties = properties;
    }

    @GetMapping
    public Map<String, Object> health() {
        String apiKey = properties.getGemini().getApiKey();
        boolean configured = apiKey != null && !apiKey.isBlank();
        return Map.of(
                "status", "ok",
                "geminiConfigured", configured,
                "database", "PostgreSQL"
        );
    }
}
