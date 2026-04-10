package com.leobanksledger.dto.response;

import com.leobanksledger.domain.model.enums.AccountStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Schema(description = "Dados da Conta Corrente retornados pela API")
public record AccountResponse(

        @Schema(description = "Identificador único da conta")
        UUID id,

        @Schema(description = "Identificador do cliente dono da conta")
        UUID customerId,

        @Schema(description = "Saldo atual da conta em BRL", example = "1500.0000")
        BigDecimal balance,

        @Schema(description = "Status operacional da conta")
        AccountStatus status,

        @Schema(description = "Data e hora de abertura da conta")
        OffsetDateTime createdAt

) {}
