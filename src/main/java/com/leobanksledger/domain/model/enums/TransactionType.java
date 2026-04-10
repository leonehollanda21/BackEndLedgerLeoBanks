package com.leobanksledger.domain.model.enums;

/**
 * Tipo de movimentação financeira registrada em uma Transaction.
 */
public enum TransactionType {

    /** Crédito externo — entrada de dinheiro na conta. */
    DEPOSIT,

    /** Débito solicitado pelo cliente — saída de dinheiro. */
    WITHDRAWAL,

    /** Crédito recebido de uma transferência entre contas. */
    TRANSFER_IN,

    /** Débito enviado em uma transferência entre contas. */
    TRANSFER_OUT,

    /** Débito gerado pelo OMS para executar uma ordem de investimento. */
    INVESTMENT_DEBIT
}
