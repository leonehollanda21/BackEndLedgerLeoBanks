package com.leobanksledger.service;

import com.leobanksledger.domain.model.Account;
import com.leobanksledger.domain.model.Transaction;
import com.leobanksledger.domain.model.enums.TransactionType;
import com.leobanksledger.dto.request.DepositRequest;
import com.leobanksledger.dto.request.TransferRequest;
import com.leobanksledger.dto.request.WithdrawalRequest;
import com.leobanksledger.dto.response.TransactionResponse;
import com.leobanksledger.mapper.TransactionMapper;
import com.leobanksledger.repository.AccountRepository;
import com.leobanksledger.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class TransactionService {

    private final AccountService accountService;
    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final TransactionMapper transactionMapper;
    private final EventPublisherService eventPublisher;

    // ── Depósito ─────────────────────────────────────────────────────────────

    @CacheEvict(value = "account-balance", key = "#accountId")
    @Transactional
    public TransactionResponse deposit(UUID accountId, DepositRequest request) {
        log.info("Depósito: accountId={} | amount={}", accountId, request.amount());

        Account account = accountService.findAccountOrThrow(accountId);
        account.credit(request.amount());
        accountRepository.save(account);

        Transaction transaction = saveTransaction(
                account.getId(), request.amount(), TransactionType.DEPOSIT, request.referenceId()
        );

        eventPublisher.publishBalanceUpdated(buildPayload(account));
        return transactionMapper.toResponse(transaction);
    }

    // ── Saque ────────────────────────────────────────────────────────────────

    @CacheEvict(value = "account-balance", key = "#accountId")
    @Transactional
    public TransactionResponse withdraw(UUID accountId, WithdrawalRequest request) {
        log.info("Saque: accountId={} | amount={}", accountId, request.amount());

        Account account = accountService.findAccountOrThrow(accountId);
        account.debit(request.amount());
        accountRepository.save(account);

        Transaction transaction = saveTransaction(
                account.getId(), request.amount(), TransactionType.WITHDRAWAL, request.referenceId()
        );

        eventPublisher.publishBalanceUpdated(buildPayload(account));
        return transactionMapper.toResponse(transaction);
    }

    // ── Débito de Operação B3 (OMS) ──────────────────────────────────────────

    @CacheEvict(value = "account-balance", key = "#accountId")
    @Transactional
    public void processOrderPayment(UUID accountId, java.math.BigDecimal amount, UUID orderId) {
        log.info("Débito OMS: accountId={} | orderId={} | amount={}", accountId, orderId, amount);

        Account account = accountService.findAccountOrThrow(accountId);
        account.debit(amount);
        accountRepository.save(account);

        Transaction transaction = saveTransaction(
                account.getId(), amount, TransactionType.WITHDRAWAL, "ORDER:" + orderId
        );

        eventPublisher.publishBalanceUpdated(buildPayload(account));
    }

    // ── Transferência ─────────────────────────────────────────────────────────

    @Transactional
    public TransactionResponse transfer(UUID sourceAccountId, TransferRequest request) {
        log.info("Transferência: from={} | to={} | amount={}",
                sourceAccountId, request.targetAccountId(), request.amount());

        Account source = accountService.findAccountOrThrow(sourceAccountId);
        Account target = accountService.findAccountOrThrow(request.targetAccountId());

        source.debit(request.amount());
        target.credit(request.amount());

        accountRepository.save(source);
        accountRepository.save(target);

        // Gera lançamentos em ambas as contas
        saveTransaction(target.getId(), request.amount(), TransactionType.TRANSFER_IN, request.referenceId());
        Transaction outTx = saveTransaction(
                source.getId(), request.amount(), TransactionType.TRANSFER_OUT, request.referenceId()
        );

        eventPublisher.publishBalanceUpdated(buildPayload(source));
        eventPublisher.publishBalanceUpdated(buildPayload(target));

        return transactionMapper.toResponse(outTx);
    }

    // ── Extrato (paginado) ───────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public Page<TransactionResponse> getStatement(UUID accountId, Pageable pageable) {
        // Valida se a conta existe antes de buscar o extrato
        accountService.findAccountOrThrow(accountId);
        return transactionRepository.findByAccountId(accountId, pageable)
                .map(transactionMapper::toResponse);
    }

    // ── Helpers Privados ─────────────────────────────────────────────────────

    private Transaction saveTransaction(UUID accountId, java.math.BigDecimal amount,
                                        TransactionType type, String referenceId) {
        Transaction tx = Transaction.builder()
                .accountId(accountId)
                .amount(amount)
                .type(type)
                .referenceId(referenceId)
                .build();
        return transactionRepository.save(tx);
    }

    private Object buildPayload(Account account) {
        return new java.util.HashMap<>(java.util.Map.of(
                "accountId",  account.getId(),
                "customerId", account.getCustomerId(),
                "newBalance", account.getBalance(),
                "status",     account.getStatus()
        ));
    }
}
