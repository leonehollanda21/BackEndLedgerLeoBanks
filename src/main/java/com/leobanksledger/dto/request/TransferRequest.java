package com.leobanksledger.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.UUID;

@Schema(description = "Requisição de transferência entre contas LeoBanks")
public record TransferRequest(

        @NotNull(message = "A conta de destino é obrigatória")
        @Schema(description = "UUID da conta de destino", example = "b5d6e3f2-5678-1234-dcba-fedcba654321")
        UUID targetAccountId,

        @NotNull(message = "O valor da transferência é obrigatório")
        @DecimalMin(value = "0.01", message = "O valor mínimo de transferência é R$ 0,01")
        @Schema(description = "Valor a ser transferido", example = "250.00")
        BigDecimal amount,

        @Schema(description = "Descrição ou referência opcional da transferência")
        String referenceId

) {}
