package com.zardigitalwallet.integration;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class WalletIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    // Test 1: Retrieve wallet balance successfully
    @Test
    void shouldRetrieveWalletBalanceSuccessfully() throws Exception {

        String email = "wallet-" + UUID.randomUUID() + "@example.com";

        // Register a new user
        String registerRequest = """
                {
                    "fullName": "Wallet Test User",
                    "email": "%s",
                    "password": "Password123"
                }
                """.formatted(email);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerRequest))
                .andExpect(status().isCreated());

        // Log in to obtain a JWT token
        String loginRequest = """
                {
                    "email": "%s",
                    "password": "Password123"
                }
                """.formatted(email);

        MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginRequest))
                .andExpect(status().isOk())
                .andReturn();

        // Extract the JWT token from the login response
        JsonNode response = objectMapper.readTree(
                loginResult.getResponse().getContentAsString()
        );

        String token = response.get("token").asText();

        // Retrieve wallet balance using the JWT token
        mockMvc.perform(get("/api/wallet/balance")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(0.0))
                .andExpect(jsonPath("$.currency").value("ZAR"));
    }

    // Test 2: Reject wallet access without authentication
    @Test
    void shouldRejectUnauthenticatedWalletAccess() throws Exception {

        mockMvc.perform(get("/api/wallet/balance"))
                .andExpect(status().isUnauthorized());
    }
}