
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
class TransactionHistoryIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldRetrieveTransactionHistorySuccessfully() throws Exception {

        String email = "history-" + UUID.randomUUID() + "@test.com";

        // Register user
        String registrationRequest = """
                {
                    "fullName": "History Test User",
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

        // Deposit R250
        String depositRequest = """
                {
                    "amount": 250.00
                }
                """;

        mockMvc.perform(post("/api/wallet/deposit")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(depositRequest))
                .andExpect(status().isCreated());

        // Retrieve transaction history
        mockMvc.perform(get("/api/wallet/transactions")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].amount").value(250.00))
                .andExpect(jsonPath("$[0].transactionType").value("DEPOSIT"))
                .andExpect(jsonPath("$[0].status").value("COMPLETED"));
    }

    @Test
    void shouldRejectUnauthenticatedTransactionHistoryAccess() throws Exception {

        mockMvc.perform(get("/api/wallet/transactions"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldNotAllowUsersToViewAnotherUsersTransactions() throws Exception {

        String userAEmail = "user-a-" + UUID.randomUUID() + "@test.com";
        String userBEmail = "user-b-" + UUID.randomUUID() + "@test.com";

        // Register User A
        String userARegistration = """
            {
                "fullName": "User A",
                "email": "%s",
                "password": "Password123"
            }
            """.formatted(userAEmail);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(userARegistration))
                .andExpect(status().isCreated());

        // Register User B
        String userBRegistration = """
            {
                "fullName": "User B",
                "email": "%s",
                "password": "Password123"
            }
            """.formatted(userBEmail);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(userBRegistration))
                .andExpect(status().isCreated());

        // Login User A
        String userALogin = """
            {
                "email": "%s",
                "password": "Password123"
            }
            """.formatted(userAEmail);

        MvcResult userALoginResult = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(userALogin))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode userALoginJson = objectMapper.readTree(
                userALoginResult.getResponse().getContentAsString()
        );

        String userAToken = userALoginJson.get("token").asText();

        // Login User B
        String userBLogin = """
            {
                "email": "%s",
                "password": "Password123"
            }
            """.formatted(userBEmail);

        MvcResult userBLoginResult = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(userBLogin))
                .andExpect(status().isOk())
                .andReturn();

        JsonNode userBLoginJson = objectMapper.readTree(
                userBLoginResult.getResponse().getContentAsString()
        );

        String userBToken = userBLoginJson.get("token").asText();

        // User A deposits R250
        String depositRequest = """
            {
                "amount": 250.00
            }
            """;

        mockMvc.perform(post("/api/wallet/deposit")
                        .header("Authorization", "Bearer " + userAToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(depositRequest))
                .andExpect(status().isCreated());

        // User B retrieves their transaction history
        mockMvc.perform(get("/api/wallet/transactions")
                        .header("Authorization", "Bearer " + userBToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());
    }
}