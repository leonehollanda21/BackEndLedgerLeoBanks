package com.leobanksledger.service;

import com.leobanksledger.domain.model.Account;
import com.leobanksledger.domain.model.Transaction;
import com.leobanksledger.domain.model.enums.AccountStatus;
import com.leobanksledger.domain.model.enums.TransactionType;
import com.leobanksledger.dto.request.DepositRequest;
import com.leobanksledger.dto.request.WithdrawalRequest;
import com.leobanksledger.dto.response.TransactionResponse;
import com.leobanksledger.exception.InsufficientFundsException;
import com.leobanksledger.mapper.TransactionMapper;
import com.leobanksledger.repository.AccountRepository;
import com.leobanksledger.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("TransactionService — Testes Unitários")
class TransactionServiceTest {

    @Mock private AccountService accountService;
    @Mock private AccountRepository accountRepository;
    @Mock private TransactionRepository transactionRepository;
    @Mock private TransactionMapper transactionMapper;
    @Mock private EventPublisherService eventPublisher;

    @InjectMocks
    private TransactionService transactionService;

    private UUID accountId;
    private Account account;

    @BeforeEach
    void setUp() {
        accountId = UUID.randomUUID();
        account = Account.builder()
                .id(accountId)
                .customerId(UUID.randomUUID())
                .balance(new BigDecimal("1000.00"))
                .status(AccountStatus.ACTIVE)
                .createdAt(OffsetDateTime.now())
                .build();
    }

    @Test
    @DisplayName("deposit() — deve creditar valor e salvar transação do tipo DEPOSIT")
    void shouldDepositSuccessfully() {
        DepositRequest request = new DepositRequest(new BigDecimal("500.00"), null);
        Transaction savedTx = Transaction.builder()
                .id(UUID.randomUUID()).accountId(accountId)
                .amount(request.amount()).type(TransactionType.DEPOSIT)
                .timestamp(OffsetDateTime.now()).build();

        TransactionResponse expected = new TransactionResponse(
                savedTx.getId(), accountId, request.amount(),
                TransactionType.DEPOSIT, savedTx.getTimestamp(), null);

        when(accountService.findAccountOrThrow(accountId)).thenReturn(account);
        when(accountRepository.save(account)).thenReturn(account);
        when(transactionRepository.save(any())).thenReturn(savedTx);
        when(transactionMapper.toResponse(savedTx)).thenReturn(expected);

        TransactionResponse result = transactionService.deposit(accountId, request);

        assertThat(result.type()).isEqualTo(TransactionType.DEPOSIT);
        assertThat(result.amount()).isEqualByComparingTo(new BigDecimal("500.00"));
        verify(eventPublisher).publishBalanceUpdated(any());
    }

    @Test
    @DisplayName("withdraw() — deve lançar InsufficientFundsException quando saldo insuficiente")
    void shouldThrowInsufficientFundsOnWithdraw() {
        WithdrawalRequest request = new WithdrawalRequest(new BigDecimal("9999.00"), null);
        when(accountService.findAccountOrThrow(accountId)).thenReturn(account);

        // account.balance = 1000.00, request.amount = 9999.00 → deve lançar
        assertThatThrownBy(() -> transactionService.withdraw(accountId, request))
                .isInstanceOf(InsufficientFundsException.class);

        verify(transactionRepository, never()).save(any());
        verify(eventPublisher, never()).publishBalanceUpdated(any());
    }

    @Test
    @DisplayName("withdraw() — deve debitar valor quando saldo suficiente")
    void shouldWithdrawSuccessfully() {
        WithdrawalRequest request = new WithdrawalRequest(new BigDecimal("200.00"), null);
        Transaction savedTx = Transaction.builder()
                .id(UUID.randomUUID()).accountId(accountId)
                .amount(request.amount()).type(TransactionType.WITHDRAWAL)
                .timestamp(OffsetDateTime.now()).build();

        TransactionResponse expected = new TransactionResponse(
                savedTx.getId(), accountId, request.amount(),
                TransactionType.WITHDRAWAL, savedTx.getTimestamp(), null);

        when(accountService.findAccountOrThrow(accountId)).thenReturn(account);
        when(accountRepository.save(account)).thenReturn(account);
        when(transactionRepository.save(any())).thenReturn(savedTx);
        when(transactionMapper.toResponse(savedTx)).thenReturn(expected);

        TransactionResponse result = transactionService.withdraw(accountId, request);

        assertThat(result.type()).isEqualTo(TransactionType.WITHDRAWAL);
        verify(eventPublisher).publishBalanceUpdated(any());
    }
}
