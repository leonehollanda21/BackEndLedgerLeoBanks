package com.leobanksledger.controller;

import com.leobanksledger.domain.model.enums.AccountStatus;
import com.leobanksledger.dto.request.CreateAccountRequest;
import com.leobanksledger.dto.response.AccountResponse;
import com.leobanksledger.service.AccountService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/v1/accounts")
@RequiredArgsConstructor
@Tag(name = "Accounts", description = "Gestão de Contas Correntes")
public class AccountController {

    private final AccountService accountService;

    // ── POST /v1/accounts ─────────────────────────────────────────────────────

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Abrir nova conta corrente",
               description = "Cria uma conta ativa com saldo zero para o cliente informado.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Conta criada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos na requisição")
    })
    public ResponseEntity<AccountResponse> create(@Valid @RequestBody CreateAccountRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(accountService.create(request));
    }

    // ── GET /v1/accounts/{id} ─────────────────────────────────────────────────

    @GetMapping("/{id}")
    @Operation(summary = "Buscar conta por ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Conta encontrada"),
            @ApiResponse(responseCode = "404", description = "Conta não encontrada")
    })
    public ResponseEntity<AccountResponse> findById(
            @Parameter(description = "UUID da conta") @PathVariable UUID id) {
        return ResponseEntity.ok(accountService.findById(id));
    }

    // ── GET /v1/accounts?customerId={uuid} ────────────────────────────────────

    @GetMapping
    @Operation(summary = "Buscar contas por cliente",
               description = "Retorna todas as contas associadas ao customerId informado.")
    public ResponseEntity<List<AccountResponse>> findByCustomerId(
            @Parameter(description = "UUID do cliente") @RequestParam UUID customerId) {
        return ResponseEntity.ok(accountService.findByCustomerId(customerId));
    }

    // ── PATCH /v1/accounts/{id}/status ────────────────────────────────────────

    @PatchMapping("/{id}/status")
    @Operation(summary = "Alterar status da conta",
               description = "Permite bloquear, desbloquear ou encerrar uma conta.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Status alterado com sucesso"),
            @ApiResponse(responseCode = "404", description = "Conta não encontrada")
    })
    public ResponseEntity<AccountResponse> changeStatus(
            @PathVariable UUID id,
            @RequestParam AccountStatus status) {
        return ResponseEntity.ok(accountService.changeStatus(id, status));
    }
}
