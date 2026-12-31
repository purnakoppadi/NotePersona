package com.notepersona.service;

import com.notepersona.config.AppProperties;
import org.springframework.stereotype.Service;

import java.util.Map;

/** Builds the answer for the health check. */
@Service
public class HealthService {

    private final AppProperties properties;

    public HealthService(AppProperties properties) {
        this.properties = properties;
    }

    public Map<String, Object> getHealth() {
        return Map.of(
                "status", "ok",
                "geminiConfigured", properties.getGemini().isConfigured(),
                "database", "PostgreSQL"
        );
    }
}
