package com.leobanksledger.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.leobanksledger.dto.request.CreateAccountRequest;
import com.leobanksledger.dto.response.AccountResponse;
import com.leobanksledger.domain.model.enums.AccountStatus;
import com.leobanksledger.exception.AccountNotFoundException;
import com.leobanksledger.service.AccountService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(AccountController.class)
@DisplayName("AccountController — Testes de Integração Web")
class AccountControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AccountService accountService;

    private final UUID customerId = UUID.randomUUID();
    private final UUID accountId  = UUID.randomUUID();

    @Test
    @DisplayName("POST /v1/accounts — deve retornar 201 e conta criada")
    void shouldCreateAccountAndReturn201() throws Exception {
        CreateAccountRequest request = new CreateAccountRequest(customerId);
        AccountResponse response = new AccountResponse(
                accountId, customerId, BigDecimal.ZERO, AccountStatus.ACTIVE, OffsetDateTime.now());

        when(accountService.create(any())).thenReturn(response);

        mockMvc.perform(post("/v1/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(accountId.toString()))
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andExpect(jsonPath("$.balance").value(0));
    }

    @Test
    @DisplayName("POST /v1/accounts — deve retornar 400 quando customerId ausente")
    void shouldReturn400WhenCustomerIdIsNull() throws Exception {
        String invalidBody = "{}";

        mockMvc.perform(post("/v1/accounts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidBody))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("GET /v1/accounts/{id} — deve retornar 200 com conta existente")
    void shouldReturnAccountById() throws Exception {
        AccountResponse response = new AccountResponse(
                accountId, customerId, new BigDecimal("500.00"), AccountStatus.ACTIVE, OffsetDateTime.now());

        when(accountService.findById(accountId)).thenReturn(response);

        mockMvc.perform(get("/v1/accounts/{id}", accountId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(accountId.toString()));
    }

    @Test
    @DisplayName("GET /v1/accounts/{id} — deve retornar 404 para conta inexistente")
    void shouldReturn404WhenNotFound() throws Exception {
        when(accountService.findById(accountId)).thenThrow(new AccountNotFoundException(accountId));

        mockMvc.perform(get("/v1/accounts/{id}", accountId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }
}
