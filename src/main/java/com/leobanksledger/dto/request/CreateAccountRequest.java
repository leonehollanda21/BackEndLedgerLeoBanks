package com.leobanksledger.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

@Schema(description = "Dados necessários para abertura de uma nova Conta Corrente")
public record CreateAccountRequest(

        @NotNull(message = "O ID do cliente é obrigatório")
        @Schema(description = "UUID do cliente originado no serviço de Cadastro/KYC",
                example = "a3f4c2d1-1234-5678-abcd-ef0123456789")
        UUID customerId

) {}
