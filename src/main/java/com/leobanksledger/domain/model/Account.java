package com.leobanksledger.domain.model;

import com.leobanksledger.domain.model.enums.AccountStatus;
import com.leobanksledger.exception.AccountBlockedException;
import com.leobanksledger.exception.InsufficientFundsException;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "accounts")
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(nullable = false, updatable = false)
    private UUID id;

    @Column(name = "customer_id", nullable = false, updatable = false)
    private UUID customerId;

    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal balance;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AccountStatus status;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;


    public void credit(BigDecimal amount) {
        validateAccountIsActive();
        this.balance = this.balance.add(amount);
    }

    public void debit(BigDecimal amount) {
        validateAccountIsActive();
        if (this.balance.compareTo(amount) < 0) {
            throw new InsufficientFundsException(
                    "Saldo insuficiente. Saldo atual: " + this.balance + " | Solicitado: " + amount
            );
        }
        this.balance = this.balance.subtract(amount);
    }

    public void changeStatus(AccountStatus newStatus) {
        this.status = newStatus;
    }


    private void validateAccountIsActive() {
        if (this.status != AccountStatus.ACTIVE) {
            throw new AccountBlockedException(
                    "Operação não permitida. Status da conta: " + this.status
            );
        }
    }
}
