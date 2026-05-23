package ru.medvedev.lab5.security;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import ru.medvedev.lab5.application.abstraction.repository.UserRepository;
import ru.medvedev.lab5.domain.model.users.Role;
import ru.medvedev.lab5.domain.model.users.User;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.UUID;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("test")
class AuthIntegrationTest {

    @Autowired private WebApplicationContext context;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private UserRepository userRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
        seedClient("alice", "alice-pass");
    }

    private void seedClient(String login, String rawPassword) {
        if (userRepository.existsByLogin(login)) return;
        userRepository.save(new User(
            UUID.randomUUID().toString(),
            login,
            passwordEncoder.encode(rawPassword),
            "Alice Test",
            25, "FEMALE", null,
            Role.CLIENT));
    }

    private String login(String username, String password) throws Exception {
        MvcResult res = mvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"login\":\"" + username + "\",\"password\":\"" + password + "\"}"))
            .andExpect(status().isOk())
            .andReturn();
        JsonNode tree = objectMapper.readTree(res.getResponse().getContentAsString());
        return tree.get("accessToken").asText();
    }

    @Test
    void unauthenticatedRequestReturns401() throws Exception {
        mvc.perform(get("/api/users/me"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void swaggerIsPubliclyAccessible() throws Exception {
        mvc.perform(get("/v3/api-docs"))
            .andExpect(status().isOk());
    }

    @Test
    void loginWithValidCredentialsReturnsJwt() throws Exception {
        mvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"login\":\"boss\",\"password\":\"boss\"}"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.accessToken").isNotEmpty())
            .andExpect(jsonPath("$.tokenType").value("Bearer"))
            .andExpect(jsonPath("$.expiresIn").isNumber());
    }

    @Test
    void loginWithWrongPasswordReturns401() throws Exception {
        mvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"login\":\"boss\",\"password\":\"wrong\"}"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void loginWithUnknownUserReturns401() throws Exception {
        mvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"login\":\"ghost\",\"password\":\"x\"}"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void loginWithBlankFieldsReturns400() throws Exception {
        mvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"login\":\"\",\"password\":\"\"}"))
            .andExpect(status().isBadRequest());
    }

    @Test
    void adminCanAccessAdminEndpoints() throws Exception {
        String token = login("boss", "boss");
        mvc.perform(get("/api/admin/users").header("Authorization", "Bearer " + token))
            .andExpect(status().isOk());
    }

    @Test
    void clientCannotAccessAdminEndpoints() throws Exception {
        String token = login("alice", "alice-pass");
        mvc.perform(get("/api/admin/users").header("Authorization", "Bearer " + token))
            .andExpect(status().isForbidden());
    }

    @Test
    void clientCanAccessOwnProfile() throws Exception {
        String token = login("alice", "alice-pass");
        mvc.perform(get("/api/users/me").header("Authorization", "Bearer " + token))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.login").value("alice"))
            .andExpect(jsonPath("$.role").value("CLIENT"));
    }

    @Test
    void garbageTokenReturns401() throws Exception {
        mvc.perform(get("/api/users/me").header("Authorization", "Bearer not-a-real-jwt"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void adminCreatesNewClientWhoCanThenLogIn() throws Exception {
        String adminToken = login("boss", "boss");

        String body = """
            {
              "id": "u-new-1",
              "login": "newclient",
              "password": "secret123",
              "fullName": "New Client",
              "age": 22,
              "gender": "MALE",
              "hairColor": "BROWN"
            }
            """;

        mvc.perform(post("/api/admin/users")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(body))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.login").value("newclient"))
            .andExpect(jsonPath("$.role").value("CLIENT"));

        String newToken = login("newclient", "secret123");
        mvc.perform(get("/api/users/me").header("Authorization", "Bearer " + newToken))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.login").value("newclient"));
    }
}
