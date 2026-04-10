package com.leobanksledger.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

@Schema(description = "Requisição de depósito em uma conta")
public record DepositRequest(

        @NotNull(message = "O valor do depósito é obrigatório")
        @DecimalMin(value = "0.01", message = "O valor mínimo de depósito é R$ 0,01")
        @Schema(description = "Valor a ser creditado na conta", example = "1500.00")
        BigDecimal amount,

        @Schema(description = "ID de rastreabilidade externo (opcional)", example = "PIX-20240101-001")
        String referenceId

) {}
