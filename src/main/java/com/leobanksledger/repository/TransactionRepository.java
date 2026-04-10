package com.leobanksledger.repository;

import com.leobanksledger.domain.model.Transaction;
import com.leobanksledger.domain.model.enums.TransactionType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, UUID> {

    /** Extrato paginado de uma conta — ordenado por timestamp DESC via Pageable. */
    Page<Transaction> findByAccountId(UUID accountId, Pageable pageable);

    /** Transações de uma conta por tipo (ex.: apenas saques). */
    List<Transaction> findByAccountIdAndType(UUID accountId, TransactionType type);

    /** Transações de uma conta em um intervalo de datas. */
    List<Transaction> findByAccountIdAndTimestampBetween(
            UUID accountId,
            OffsetDateTime from,
            OffsetDateTime to
    );

    /** Rastreia uma transação pela referência externa (ex: ID da ordem do OMS). */
    List<Transaction> findByReferenceId(String referenceId);
}
