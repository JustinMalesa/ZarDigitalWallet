package com.zardigitalwallet.integration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class UserRegistrationIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    // Test 1: Verify that the Spring application context loads.
    @Test
    void contextLoads() {
    }

    // Test 2: Verify successful user registration.
    @Test
    void shouldRegisterUserSuccessfully() throws Exception {

        String email = "integration-" + UUID.randomUUID() + "@example.com";

        String requestBody = """
                {
                    "fullName": "Integration Test User",
                    "email": "%s",
                    "password": "Password123"
                }
                """.formatted(email);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.fullName").value("Integration Test User"))
                .andExpect(jsonPath("$.email").value(email));
    }

    // Test 3: Verify that duplicate email registration is rejected.
    @Test
    void shouldRejectDuplicateEmail() throws Exception {

        String email = "duplicate-" + UUID.randomUUID() + "@example.com";

        String requestBody = """
                {
                    "fullName": "Duplicate Test User",
                    "email": "%s",
                    "password": "Password123"
                }
                """.formatted(email);

        // First registration should succeed.
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated());

        // Second registration should be rejected.
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());
    }

    // Test 4: Verify that invalid email addresses are rejected.
    @Test
    void shouldRejectInvalidEmail() throws Exception {

        String requestBody = """
                {
                    "fullName": "Invalid Email User",
                    "email": "not-an-email",
                    "password": "Password123"
                }
                """;

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());
    }

    // Test 5: Verify that blank full names are rejected.
    @Test
    void shouldRejectBlankFullName() throws Exception {

        String requestBody = """
                {
                    "fullName": "",
                    "email": "blank.name@example.com",
                    "password": "Password123"
                }
                """;

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());
    }

    // Test 6: Verify that passwords shorter than 8 characters are rejected.
    @Test
    void shouldRejectShortPassword() throws Exception {

        String requestBody = """
                {
                    "fullName": "Short Password User",
                    "email": "short.password@example.com",
                    "password": "Pass12"
                }
                """;

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());
    }

    // Test 7: Verify that passwords longer than 72 characters are rejected.
    @Test
    void shouldRejectPasswordLongerThan72Characters() throws Exception {

        String longPassword = "A".repeat(73);

        String requestBody = """
                {
                    "fullName": "Long Password User",
                    "email": "long.password@example.com",
                    "password": "%s"
                }
                """.formatted(longPassword);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());
    }

    // Test 8: Verify that missing email addresses are rejected.
    @Test
    void shouldRejectMissingEmail() throws Exception {

        String requestBody = """
                {
                    "fullName": "Missing Email User",
                    "email": "",
                    "password": "Password123"
                }
                """;

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());
    }

    // Test 9: Verify that missing passwords are rejected.
    @Test
    void shouldRejectMissingPassword() throws Exception {

        String requestBody = """
                {
                    "fullName": "Missing Password User",
                    "email": "missing.password@example.com",
                    "password": ""
                }
                """;

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());
    }
    @Test
    void shouldRejectMalformedJson() throws Exception {

        String requestBody = """
            {
                "fullName": "Malformed User",
                "email": "malformed@example.com",
                "password": "Password123"
            """;

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());
    }
}