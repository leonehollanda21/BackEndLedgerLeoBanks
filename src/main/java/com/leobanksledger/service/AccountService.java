package com.leobanksledger.service;

import com.leobanksledger.domain.model.Account;
import com.leobanksledger.domain.model.enums.AccountStatus;
import com.leobanksledger.dto.request.CreateAccountRequest;
import com.leobanksledger.dto.response.AccountResponse;
import com.leobanksledger.exception.AccountNotFoundException;
import com.leobanksledger.mapper.AccountMapper;
import com.leobanksledger.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AccountService {

    private final AccountRepository accountRepository;
    private final AccountMapper accountMapper;

    // ── Criar Conta ──────────────────────────────────────────────────────────

    @Transactional
    public AccountResponse create(CreateAccountRequest request) {
        log.info("Criando conta para customerId={}", request.customerId());

        Account account = Account.builder()
                .customerId(request.customerId())
                .balance(BigDecimal.ZERO)
                .status(AccountStatus.ACTIVE)
                .build();

        Account saved = accountRepository.save(account);
        log.info("Conta criada: id={}", saved.getId());
        return accountMapper.toResponse(saved);
    }

    // ── Buscar por ID ────────────────────────────────────────────────────────

    @Cacheable(value = "accounts", key = "#id")
    @Transactional(readOnly = true)
    public AccountResponse findById(UUID id) {
        return accountRepository.findById(id)
                .map(accountMapper::toResponse)
                .orElseThrow(() -> new AccountNotFoundException(id));
    }

    // ── Buscar por Cliente ───────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public List<AccountResponse> findByCustomerId(UUID customerId) {
        return accountRepository.findByCustomerId(customerId)
                .stream()
                .map(accountMapper::toResponse)
                .toList();
    }

    // ── Alterar Status ───────────────────────────────────────────────────────

    @CacheEvict(value = "accounts", key = "#id")
    @Transactional
    public AccountResponse changeStatus(UUID id, AccountStatus newStatus) {
        log.info("Alterando status da conta id={} para {}", id, newStatus);

        Account account = findAccountOrThrow(id);
        account.changeStatus(newStatus);
        return accountMapper.toResponse(accountRepository.save(account));
    }

    // ── Helper Interno ───────────────────────────────────────────────────────

    /**
     * Carrega a entidade Account do banco. Usado internamente por TransactionService
     * para garantir que as regras de negócio sejam aplicadas na entidade correta.
     */
    public Account findAccountOrThrow(UUID id) {
        return accountRepository.findById(id)
                .orElseThrow(() -> new AccountNotFoundException(id));
    }
}
