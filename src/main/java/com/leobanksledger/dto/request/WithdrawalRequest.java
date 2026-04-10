package com.leobanksledger.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

@Schema(description = "Requisição de saque de uma conta")
public record WithdrawalRequest(

        @NotNull(message = "O valor do saque é obrigatório")
        @DecimalMin(value = "0.01", message = "O valor mínimo de saque é R$ 0,01")
        @Schema(description = "Valor a ser debitado da conta", example = "500.00")
        BigDecimal amount,

        @Schema(description = "ID de rastreabilidade externo (opcional)")
        String referenceId

) {}
