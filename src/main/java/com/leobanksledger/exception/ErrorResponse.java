package com.leobanksledger.exception;

import java.time.OffsetDateTime;

/**
 * Corpo padronizado de respostas de erro da API.
 * Segue o formato RFC 7807 (Problem Details for HTTP APIs).
 */
public record ErrorResponse(

        /** Momento em que o erro ocorreu. */
        OffsetDateTime timestamp,

        /** HTTP status code. */
        int status,

        /** Mensagem descritiva do erro. */
        String message,

        /** Endpoint que gerou o erro. */
        String path

) {
    public static ErrorResponse of(int status, String message, String path) {
        return new ErrorResponse(OffsetDateTime.now(), status, message, path);
    }
}
