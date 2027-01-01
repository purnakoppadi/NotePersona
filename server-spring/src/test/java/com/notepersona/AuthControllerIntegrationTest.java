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
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Tests register, login, the health check and the login protection, with an in-memory database. */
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
    void registerReturnsTokenAndUserWithDefaultSettings() throws Exception {
        register("Asha Rao", "Asha@Example.com", "password123")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.user.name").value("Asha Rao"))
                .andExpect(jsonPath("$.user.email").value("asha@example.com"))
                .andExpect(jsonPath("$.user.codingLanguage").value("Java"))
                .andExpect(jsonPath("$.user.defaultStyle").value("cheat_sheet"));
    }

    @Test
    void registerCreatesOneDsaStyleProfile() throws Exception {
        JsonNode json = readJson(register("Asha Rao", "asha@example.com", "password123"));
        UUID userId = UUID.fromString(json.get("user").get("id").asText());

        assertThat(styleProfileRepository.count()).isEqualTo(1);
        assertThat(styleProfileRepository.findByUserIdAndSubject(userId, "DSA")).isPresent();
    }

    @Test
    void newUserCanReadAccountAndProfile() throws Exception {
        JsonNode json = readJson(register("Asha Rao", "asha@example.com", "password123"));
        String token = "Bearer " + json.get("token").asText();

        mockMvc.perform(get("/api/auth/me").header(HttpHeaders.AUTHORIZATION, token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("asha@example.com"))
                .andExpect(jsonPath("$.name").value("Asha Rao"));

        mockMvc.perform(get("/api/profile").header(HttpHeaders.AUTHORIZATION, token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user.coding_language").value("Java"))
                .andExpect(jsonPath("$.user.default_style").value("cheat_sheet"))
                .andExpect(jsonPath("$.custom_instructions").value(""))
                .andExpect(jsonPath("$.style_profiles").doesNotExist());
    }

    @Test
    void registerRejectsEmailThatIsAlreadyUsed() throws Exception {
        register("Dev", "dev@example.com", "password123").andExpect(status().isCreated());

        register("Dev", "dev@example.com", "password123")
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").isNotEmpty());
    }

    @Test
    void registerRejectsInvalidData() throws Exception {
        register("", "not-an-email", "short")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").isNotEmpty());
    }

    @Test
    void registerAcceptsPasswordsUntil72Bytes() throws Exception {
        register("Asha", "asha@example.com", "a".repeat(72)).andExpect(status().isCreated());

        for (String tooLong : List.of("a".repeat(73), "\u0915".repeat(30))) {
            register("Ravi", "ravi@example.com", tooLong)
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.error").value("This password is too long. Please use a shorter one."));
        }
    }

    @Test
    void loginReturnsTokenAndUser() throws Exception {
        register("Kiran", "kiran@example.com", "secret123").andExpect(status().isCreated());

        login("kiran@example.com", "secret123")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.user.email").value("kiran@example.com"));
    }

    @Test
    void loginRejectsWrongPassword() throws Exception {
        register("Kiran", "kiran@example.com", "secret123").andExpect(status().isCreated());

        login("kiran@example.com", "wrongpass")
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.error").value("Invalid email or password."));
    }

    @Test
    void protectedUrlsReturn401WithoutValidToken() throws Exception {
        String noteUrl = "/api/notes/" + UUID.randomUUID();
        List<MockHttpServletRequestBuilder> requests = List.of(
                get("/api/auth/me"),
                get("/api/auth/me").header(HttpHeaders.AUTHORIZATION, "Bearer wrong-token"),
                get("/api/profile"),
                put("/api/profile"),
                post("/api/profile/clone-style"),
                get("/api/notes"),
                post("/api/notes"),
                get("/api/notes/meta"),
                get("/api/notes/categories"),
                post("/api/notes/generate"),
                post("/api/notes/generate-from-media"),
                get("/api/notes/revision-deck"),
                delete(noteUrl),
                post(noteUrl + "/regenerate"),
                patch(noteUrl + "/revise"),
                patch(noteUrl + "/category"),
                get("/api/platforms"),
                post("/api/platforms"),
                post("/api/platforms/sync"),
                delete("/api/platforms/" + UUID.randomUUID()),
                get("/api/problems"),
                post("/api/problems/" + UUID.randomUUID() + "/note"),
                get("/api/dashboard"),
                post("/api/internal/sync"), // needs the secret header instead of a token
                get("/api/internal/sync"),
                post("/api/internal/other")
        );

        for (MockHttpServletRequestBuilder request : requests) {
            mockMvc.perform(request)
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.status").value(401));
        }
    }

    private ResultActions register(String name, String email, String password) throws Exception {
        return postJson("/api/auth/register", Map.of("name", name, "email", email, "password", password));
    }

    private ResultActions login(String email, String password) throws Exception {
        return postJson("/api/auth/login", Map.of("email", email, "password", password));
    }

    private ResultActions postJson(String url, Map<String, String> body) throws Exception {
        return mockMvc.perform(post(url)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(body)));
    }

    private JsonNode readJson(ResultActions result) throws Exception {
        return objectMapper.readTree(result.andReturn().getResponse().getContentAsString());
    }
}
