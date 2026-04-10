package com.leobanksledger.domain.model.enums;

/**
 * Estado operacional de uma Conta Corrente (Account).
 */
public enum AccountStatus {

    /** Conta ativa e apta a realizar operações. */
    ACTIVE,

    /** Conta temporariamente bloqueada — operações impedidas. */
    BLOCKED,

    /** Conta encerrada definitivamente. */
    CLOSED
}
