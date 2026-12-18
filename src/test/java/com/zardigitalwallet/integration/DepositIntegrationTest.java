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
class DepositIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldDepositMoneySuccessfully() throws Exception {

        String email = "deposit-" + UUID.randomUUID() + "@test.com";

        String registerRequest = """
                {
                    "fullName": "Deposit Test User",
                    "email": "%s",
                    "password": "Password123"
                }
                """.formatted(email);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerRequest))
                .andExpect(status().isCreated());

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

        String token = loginJson.get("token").asString();

        String depositRequest = """
                {
                    "amount": 250.00
                }
                """;

        mockMvc.perform(post("/api/wallet/deposit")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(depositRequest))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.amount").value(250.00))
                .andExpect(jsonPath("$.newBalance").value(250.00))
                .andExpect(jsonPath("$.currency").value("ZAR"))
                .andExpect(jsonPath("$.status").value("COMPLETED"));

        mockMvc.perform(get("/api/wallet/balance")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(250.00))
                .andExpect(jsonPath("$.currency").value("ZAR"));
    }

    @Test
    void shouldRejectUnauthenticatedDeposit() throws Exception {

        String depositRequest = """
                {
                    "amount": 250.00
                }
                """;

        mockMvc.perform(post("/api/wallet/deposit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(depositRequest))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldRejectZeroAmountDeposit() throws Exception {

        String email = "zero-deposit-" + UUID.randomUUID() + "@test.com";

        String registerRequest = """
                {
                    "fullName": "Zero Deposit User",
                    "email": "%s",
                    "password": "Password123"
                }
                """.formatted(email);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerRequest))
                .andExpect(status().isCreated());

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

        String token = loginJson.get("token").asString();

        String depositRequest = """
                {
                    "amount": 0.00
                }
                """;

        mockMvc.perform(post("/api/wallet/deposit")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(depositRequest))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldRejectNegativeAmountDeposit() throws Exception {

        String email = "negative-deposit-" + UUID.randomUUID() + "@test.com";

        String registerRequest = """
                {
                    "fullName": "Negative Deposit User",
                    "email": "%s",
                    "password": "Password123"
                }
                """.formatted(email);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerRequest))
                .andExpect(status().isCreated());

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

        String token = loginJson.get("token").asString();

        String depositRequest = """
                {
                    "amount": -100.00
                }
                """;

        mockMvc.perform(post("/api/wallet/deposit")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(depositRequest))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldRejectDepositWithMoreThanTwoDecimalPlaces() throws Exception {

        String email = "decimal-deposit-" + UUID.randomUUID() + "@test.com";

        String registerRequest = """
                {
                    "fullName": "Decimal Deposit User",
                    "email": "%s",
                    "password": "Password123"
                }
                """.formatted(email);

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerRequest))
                .andExpect(status().isCreated());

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

        String token = loginJson.get("token").asString();

        String depositRequest = """
                {
                    "amount": 100.999
                }
                """;

        mockMvc.perform(post("/api/wallet/deposit")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(depositRequest))
                .andExpect(status().isBadRequest());
    }
}