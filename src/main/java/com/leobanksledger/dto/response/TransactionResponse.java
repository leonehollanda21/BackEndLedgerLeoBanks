package com.leobanksledger.dto.response;

import com.leobanksledger.domain.model.enums.TransactionType;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Schema(description = "Registro de movimentação financeira (extrato)")
public record TransactionResponse(

        @Schema(description = "Identificador único da transação")
        UUID id,

        @Schema(description = "Conta vinculada à operação")
        UUID accountId,

        @Schema(description = "Valor operado em BRL", example = "500.0000")
        BigDecimal amount,

        @Schema(description = "Tipo de movimentação")
        TransactionType type,

        @Schema(description = "Momento da consolidação da transação")
        OffsetDateTime timestamp,

        @Schema(description = "ID de rastreabilidade externa (ex: ID da ordem do OMS)")
        String referenceId

) {}
