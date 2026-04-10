package com.leobanksledger.domain.model;

import com.leobanksledger.domain.model.enums.TransactionType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.Immutable;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

/**
 * Registro imutável (append-only) de todas as movimentações financeiras.
 *
 * <p>Transações NUNCA são alteradas ou deletadas após persistidas —
 * é a fonte da verdade do extrato bancário.</p>
 */
@Entity
@Immutable
@Table(name = "transactions")
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(nullable = false, updatable = false)
    private UUID id;

    /** Conta vinculada à operação. */
    @Column(name = "account_id", nullable = false, updatable = false)
    private UUID accountId;

    /** Valor operado — sempre positivo, o type indica a direção. */
    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TransactionType type;

    /** Momento exato da consolidação da transação. */
    @CreationTimestamp
    @Column(nullable = false, updatable = false)
    private OffsetDateTime timestamp;

    /**
     * ID de rastreabilidade externa.
     * Ex: ID da ordem de compra do OMS que gerou um INVESTMENT_DEBIT.
     */
    @Column(name = "reference_id")
    private String referenceId;
}
