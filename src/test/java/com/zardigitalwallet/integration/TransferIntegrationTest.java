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
class TransferIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldTransferMoneySuccessfully() throws Exception {

        String senderEmail = "sender-" + UUID.randomUUID() + "@test.com";
        String recipientEmail = "recipient-" + UUID.randomUUID() + "@test.com";

        // Register sender
        String senderRegistration = """
                {
                    "fullName": "Sender Test",
                    "email": "%s",
                    "password": "Password123"
                }
                """.formatted(senderEmail);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(senderRegistration))
                .andExpect(status().isCreated());

        // Register recipient
        String recipientRegistration = """
                {
                    "fullName": "Recipient Test",
                    "email": "%s",
                    "password": "Password123"
                }
                """.formatted(recipientEmail);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(recipientRegistration))
                .andExpect(status().isCreated());

        // Login sender
        String senderLogin = """
                {
                    "email": "%s",
                    "password": "Password123"
                }
                """.formatted(senderEmail);

        MvcResult senderLoginResult = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(senderLogin))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode senderLoginJson = objectMapper.readTree(
                senderLoginResult.getResponse().getContentAsString()
        );

        String senderToken = senderLoginJson.get("token").asText();

        // Login recipient
        String recipientLogin = """
                {
                    "email": "%s",
                    "password": "Password123"
                }
                """.formatted(recipientEmail);

        MvcResult recipientLoginResult = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(recipientLogin))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode recipientLoginJson = objectMapper.readTree(
                recipientLoginResult.getResponse().getContentAsString()
        );

        String recipientToken = recipientLoginJson.get("token").asText();

        // Deposit R250 into sender's wallet
        String depositRequest = """
                {
                    "amount": 250.00
                }
                """;

        mockMvc.perform(post("/api/wallet/deposit")
                        .header("Authorization", "Bearer " + senderToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(depositRequest))
                .andExpect(status().isCreated());

        // Transfer R100 to recipient
        String transferRequest = """
                {
                    "recipientEmail": "%s",
                    "amount": 100.00
                }
                """.formatted(recipientEmail);

        mockMvc.perform(post("/api/wallet/transfer")
                        .header("Authorization", "Bearer " + senderToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(transferRequest))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.recipientEmail").value(recipientEmail))
                .andExpect(jsonPath("$.amount").value(100.00))
                .andExpect(jsonPath("$.senderNewBalance").value(150.00))
                .andExpect(jsonPath("$.currency").value("ZAR"))
                .andExpect(jsonPath("$.status").value("COMPLETED"));

        // Confirm recipient received R100
        mockMvc.perform(get("/api/wallet/balance")
                        .header("Authorization", "Bearer " + recipientToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(100.00))
                .andExpect(jsonPath("$.currency").value("ZAR"));
    }

    @Test
    void shouldRejectUnauthenticatedTransfer() throws Exception {

        String requestBody = """
                {
                    "recipientEmail": "someone@test.com",
                    "amount": 100.00
                }
                """;

        mockMvc.perform(post("/api/wallet/transfer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldRejectTransferWithInsufficientFunds() throws Exception {

        String senderEmail = "sender-" + UUID.randomUUID() + "@test.com";
        String recipientEmail = "recipient-" + UUID.randomUUID() + "@test.com";

        // Register sender
        String senderRegistration = """
                {
                    "fullName": "Sender Test",
                    "email": "%s",
                    "password": "Password123"
                }
                """.formatted(senderEmail);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(senderRegistration))
                .andExpect(status().isCreated());

        // Register recipient
        String recipientRegistration = """
                {
                    "fullName": "Recipient Test",
                    "email": "%s",
                    "password": "Password123"
                }
                """.formatted(recipientEmail);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(recipientRegistration))
                .andExpect(status().isCreated());

        // Login sender
        String senderLogin = """
                {
                    "email": "%s",
                    "password": "Password123"
                }
                """.formatted(senderEmail);

        MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(senderLogin))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode loginJson = objectMapper.readTree(
                loginResult.getResponse().getContentAsString()
        );

        String token = loginJson.get("token").asText();

        // Attempt to transfer R100 without depositing money
        String transferRequest = """
                {
                    "recipientEmail": "%s",
                    "amount": 100.00
                }
                """.formatted(recipientEmail);

        mockMvc.perform(post("/api/wallet/transfer")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(transferRequest))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldRejectSelfTransfer() throws Exception {

        String email = "self-" + UUID.randomUUID() + "@test.com";

        // Register user
        String registrationRequest = """
                {
                    "fullName": "Self Transfer Test",
                    "email": "%s",
                    "password": "Password123"
                }
                """.formatted(email);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registrationRequest))
                .andExpect(status().isCreated());

        // Login user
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

        JsonNode loginJson = objectMapper.readTree(
                loginResult.getResponse().getContentAsString()
        );

        String token = loginJson.get("token").asText();

        // Attempt to transfer money to the same user's email
        String transferRequest = """
                {
                    "recipientEmail": "%s",
                    "amount": 100.00
                }
                """.formatted(email);

        mockMvc.perform(post("/api/wallet/transfer")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(transferRequest))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldRejectTransferToUnknownRecipient() throws Exception {

        String senderEmail = "sender-" + UUID.randomUUID() + "@test.com";
        String unknownEmail = "unknown-" + UUID.randomUUID() + "@test.com";

        // Register sender
        String registrationRequest = """
                {
                    "fullName": "Sender Test",
                    "email": "%s",
                    "password": "Password123"
                }
                """.formatted(senderEmail);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registrationRequest))
                .andExpect(status().isCreated());

        // Login sender
        String loginRequest = """
                {
                    "email": "%s",
                    "password": "Password123"
                }
                """.formatted(senderEmail);

        MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginRequest))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode loginJson = objectMapper.readTree(
                loginResult.getResponse().getContentAsString()
        );

        String token = loginJson.get("token").asText();

        // Attempt to transfer money to an unregistered email
        String transferRequest = """
                {
                    "recipientEmail": "%s",
                    "amount": 100.00
                }
                """.formatted(unknownEmail);

        mockMvc.perform(post("/api/wallet/transfer")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(transferRequest))
                .andExpect(status().isNotFound());
    }
}