package com.leobanksledger.service;

import com.leobanksledger.domain.model.Account;
import com.leobanksledger.domain.model.enums.AccountStatus;
import com.leobanksledger.dto.request.CreateAccountRequest;
import com.leobanksledger.dto.response.AccountResponse;
import com.leobanksledger.exception.AccountNotFoundException;
import com.leobanksledger.mapper.AccountMapper;
import com.leobanksledger.repository.AccountRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("AccountService — Testes Unitários")
class AccountServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private AccountMapper accountMapper;

    @InjectMocks
    private AccountService accountService;

    private UUID accountId;
    private Account account;
    private AccountResponse accountResponse;

    @BeforeEach
    void setUp() {
        accountId = UUID.randomUUID();
        account = Account.builder()
                .id(accountId)
                .customerId(UUID.randomUUID())
                .balance(BigDecimal.ZERO)
                .status(AccountStatus.ACTIVE)
                .createdAt(OffsetDateTime.now())
                .build();

        accountResponse = new AccountResponse(
                account.getId(), account.getCustomerId(),
                account.getBalance(), account.getStatus(), account.getCreatedAt()
        );
    }

    @Test
    @DisplayName("create() — deve criar conta com saldo zero e status ACTIVE")
    void shouldCreateAccountSuccessfully() {
        CreateAccountRequest request = new CreateAccountRequest(account.getCustomerId());
        when(accountRepository.save(any(Account.class))).thenReturn(account);
        when(accountMapper.toResponse(account)).thenReturn(accountResponse);

        AccountResponse result = accountService.create(request);

        assertThat(result).isNotNull();
        assertThat(result.status()).isEqualTo(AccountStatus.ACTIVE);
        assertThat(result.balance()).isEqualByComparingTo(BigDecimal.ZERO);
        verify(accountRepository, times(1)).save(any(Account.class));
    }

    @Test
    @DisplayName("findById() — deve lançar AccountNotFoundException para ID inexistente")
    void shouldThrowWhenAccountNotFound() {
        when(accountRepository.findById(accountId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> accountService.findById(accountId))
                .isInstanceOf(AccountNotFoundException.class)
                .hasMessageContaining(accountId.toString());
    }

    @Test
    @DisplayName("findById() — deve retornar conta existente")
    void shouldReturnAccountWhenFound() {
        when(accountRepository.findById(accountId)).thenReturn(Optional.of(account));
        when(accountMapper.toResponse(account)).thenReturn(accountResponse);

        AccountResponse result = accountService.findById(accountId);

        assertThat(result.id()).isEqualTo(accountId);
        verify(accountRepository).findById(accountId);
    }
}
