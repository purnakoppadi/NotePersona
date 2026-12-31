package com.notepersona.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Holds our own settings from application.yml (everything under "app"). */
@ConfigurationProperties(prefix = "app")
public class AppProperties {

    private Gemini gemini = new Gemini();
    private Platforms platforms = new Platforms();
    private Jwt jwt = new Jwt();
    private Cors cors = new Cors();

    public Gemini getGemini() {
        return gemini;
    }

    public void setGemini(Gemini gemini) {
        this.gemini = gemini;
    }

    public Platforms getPlatforms() {
        return platforms;
    }

    public void setPlatforms(Platforms platforms) {
        this.platforms = platforms;
    }

    public Jwt getJwt() {
        return jwt;
    }

    public void setJwt(Jwt jwt) {
        this.jwt = jwt;
    }

    public Cors getCors() {
        return cors;
    }

    public void setCors(Cors cors) {
        this.cors = cors;
    }

    /** Settings under app.gemini. */
    public static class Gemini {
        public static final String DEFAULT_MODEL = "gemini-3.5-flash-lite";

        private String apiKey = "";
        private String model = DEFAULT_MODEL;
        private String baseUrl = "https://generativelanguage.googleapis.com";

        public String getApiKey() {
            return apiKey;
        }

        public void setApiKey(String apiKey) {
            this.apiKey = apiKey;
        }

        public boolean isConfigured() {
            return apiKey != null && !apiKey.isBlank();
        }

        public String getModel() {
            return model;
        }

        public void setModel(String model) {
            this.model = model;
        }

        public String getBaseUrl() {
            return baseUrl;
        }

        public void setBaseUrl(String baseUrl) {
            this.baseUrl = baseUrl;
        }
    }

    /** Settings under app.platforms. PlatformSyncScheduler reads the other two settings itself. */
    public static class Platforms {
        private String syncSecret = "";
        private Duration pauseBetweenAccounts = Duration.ofSeconds(2);

        public String getSyncSecret() {
            return syncSecret;
        }

        public void setSyncSecret(String syncSecret) {
            this.syncSecret = syncSecret;
        }

        public Duration getPauseBetweenAccounts() {
            return pauseBetweenAccounts;
        }

        public void setPauseBetweenAccounts(Duration pauseBetweenAccounts) {
            this.pauseBetweenAccounts = pauseBetweenAccounts;
        }
    }

    /** Settings under app.jwt. */
    public static class Jwt {
        private String secret = "notepersona-dev-secret-key-change-me-in-production-32bytes";
        private long expirationMs = 86_400_000L;

        public String getSecret() {
            return secret;
        }

        public void setSecret(String secret) {
            this.secret = secret;
        }

        public long getExpirationMs() {
            return expirationMs;
        }

        public void setExpirationMs(long expirationMs) {
            this.expirationMs = expirationMs;
        }
    }

    /** Settings under app.cors. */
    public static class Cors {
        private String allowedOrigins = "http://localhost:5173,http://127.0.0.1:5173";

        public String getAllowedOrigins() {
            return allowedOrigins;
        }

        public void setAllowedOrigins(String allowedOrigins) {
            this.allowedOrigins = allowedOrigins;
        }

        public List<String> getOriginList() {
            if (allowedOrigins == null || allowedOrigins.isBlank()) {
                return new ArrayList<>(List.of("http://localhost:5173", "http://127.0.0.1:5173"));
            }
            return Arrays.stream(allowedOrigins.split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .toList();
        }
    }
}
