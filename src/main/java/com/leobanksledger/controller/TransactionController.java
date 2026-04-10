package com.leobanksledger.controller;

import com.leobanksledger.dto.request.DepositRequest;
import com.leobanksledger.dto.request.TransferRequest;
import com.leobanksledger.dto.request.WithdrawalRequest;
import com.leobanksledger.dto.response.TransactionResponse;
import com.leobanksledger.service.TransactionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/v1/accounts/{accountId}")
@RequiredArgsConstructor
@Tag(name = "Transactions", description = "Movimentações financeiras e extrato bancário")
public class TransactionController {

    private final TransactionService transactionService;

    // ── POST /v1/accounts/{id}/deposit ────────────────────────────────────────

    @PostMapping("/deposit")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Realizar depósito",
               description = "Credita um valor na conta. Publica evento BALANCE_UPDATED no RabbitMQ.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Depósito realizado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Valor inválido"),
            @ApiResponse(responseCode = "404", description = "Conta não encontrada"),
            @ApiResponse(responseCode = "422", description = "Conta bloqueada ou fechada")
    })
    public ResponseEntity<TransactionResponse> deposit(
            @Parameter(description = "UUID da conta") @PathVariable UUID accountId,
            @Valid @RequestBody DepositRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(transactionService.deposit(accountId, request));
    }

    // ── POST /v1/accounts/{id}/withdraw ──────────────────────────────────────

    @PostMapping("/withdraw")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Realizar saque",
               description = "Debita um valor da conta. Retorna 422 se saldo insuficiente.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Saque realizado com sucesso"),
            @ApiResponse(responseCode = "404", description = "Conta não encontrada"),
            @ApiResponse(responseCode = "422", description = "Saldo insuficiente ou conta bloqueada")
    })
    public ResponseEntity<TransactionResponse> withdraw(
            @PathVariable UUID accountId,
            @Valid @RequestBody WithdrawalRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(transactionService.withdraw(accountId, request));
    }

    // ── POST /v1/accounts/{id}/transfer ──────────────────────────────────────

    @PostMapping("/transfer")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Realizar transferência entre contas",
               description = "Debita da conta de origem e credita na conta de destino em uma única transação ACID.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Transferência realizada com sucesso"),
            @ApiResponse(responseCode = "404", description = "Conta de origem ou destino não encontrada"),
            @ApiResponse(responseCode = "422", description = "Saldo insuficiente ou conta bloqueada")
    })
    public ResponseEntity<TransactionResponse> transfer(
            @PathVariable UUID accountId,
            @Valid @RequestBody TransferRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(transactionService.transfer(accountId, request));
    }

    // ── GET /v1/accounts/{id}/statement ──────────────────────────────────────

    @GetMapping("/statement")
    @Operation(summary = "Consultar extrato bancário",
               description = "Retorna lista paginada de transações ordenadas por data/hora (mais recente primeiro).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Extrato retornado com sucesso"),
            @ApiResponse(responseCode = "404", description = "Conta não encontrada")
    })
    public ResponseEntity<Page<TransactionResponse>> getStatement(
            @PathVariable UUID accountId,
            @PageableDefault(size = 20, sort = "timestamp") Pageable pageable) {
        return ResponseEntity.ok(transactionService.getStatement(accountId, pageable));
    }
}
