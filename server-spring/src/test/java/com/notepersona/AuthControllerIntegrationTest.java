package com.notepersona;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.notepersona.repository.StyleProfileRepository;
import com.notepersona.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class AuthControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private StyleProfileRepository styleProfileRepository;

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        styleProfileRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void healthEndpointIsPublicAndReportsConfiguredState() throws Exception {
        mockMvc.perform(get("/api/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ok"))
                .andExpect(jsonPath("$.geminiConfigured").value(true))
                .andExpect(jsonPath("$.database").value("PostgreSQL"));
    }

    @Test
    void registerCreatesUserDefaultStyleProfilesAndAllowsMeLookup() throws Exception {
        String payload = objectMapper.writeValueAsString(Map.of(
                "name", "Asha Rao",
                "email", "Asha@Example.com",
                "password", "password123"
        ));

        MvcResult result = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.user.name").value("Asha Rao"))
                .andExpect(jsonPath("$.user.email").value("asha@example.com"))
                .andExpect(jsonPath("$.user.codingLanguage").value("Java"))
                .andExpect(jsonPath("$.user.defaultStyle").value("cheat_sheet"))
                .andReturn();

        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        String token = json.get("token").asText();
        UUID userId = UUID.fromString(json.get("user").get("id").asText());

        assertThat(styleProfileRepository.findAllByUserId(userId)).hasSize(3);

        mockMvc.perform(get("/api/auth/me")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("asha@example.com"))
                .andExpect(jsonPath("$.name").value("Asha Rao"));

        mockMvc.perform(get("/api/profile")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user.coding_language").value("Java"))
                .andExpect(jsonPath("$.user.default_style").value("cheat_sheet"))
                .andExpect(jsonPath("$.style_profiles.DSA").value(""))
                .andExpect(jsonPath("$.style_profiles.Aptitude").value(""))
                .andExpect(jsonPath("$.style_profiles['Core CS']").value(""));
    }

    @Test
    void registerRejectsDuplicateEmailAndInvalidPayloads() throws Exception {
        String validPayload = objectMapper.writeValueAsString(Map.of(
                "name", "Dev",
                "email", "dev@example.com",
                "password", "password123"
        ));

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validPayload))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validPayload))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").isNotEmpty());

        String invalidPayload = objectMapper.writeValueAsString(Map.of(
                "name", "",
                "email", "not-an-email",
                "password", "short"
        ));

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidPayload))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").isNotEmpty());
    }

    @Test
    void loginAuthenticatesAndRejectsWrongPasswordOrMissingToken() throws Exception {
        String registerPayload = objectMapper.writeValueAsString(Map.of(
                "name", "Kiran",
                "email", "kiran@example.com",
                "password", "secret123"
        ));

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerPayload))
                .andExpect(status().isCreated());

        String loginPayload = objectMapper.writeValueAsString(Map.of(
                "email", "kiran@example.com",
                "password", "secret123"
        ));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginPayload))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.user.email").value("kiran@example.com"));

        String badLoginPayload = objectMapper.writeValueAsString(Map.of(
                "email", "kiran@example.com",
                "password", "wrongpass"
        ));

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(badLoginPayload))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.error").value("Invalid email or password."));

        mockMvc.perform(get("/api/auth/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }
}
