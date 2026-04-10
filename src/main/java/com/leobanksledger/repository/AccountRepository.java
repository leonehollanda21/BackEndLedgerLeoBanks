package com.leobanksledger.repository;

import com.leobanksledger.domain.model.Account;
import com.leobanksledger.domain.model.enums.AccountStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AccountRepository extends JpaRepository<Account, UUID> {

    /** Busca todas as contas de um cliente (um cliente pode ter múltiplas contas). */
    List<Account> findByCustomerId(UUID customerId);

    /** Busca conta ativa de um cliente. */
    Optional<Account> findByCustomerIdAndStatus(UUID customerId, AccountStatus status);

    /** Verifica se existem contas ativas associadas ao customerId. */
    boolean existsByCustomerIdAndStatus(UUID customerId, AccountStatus status);

    /** Atualiza o status diretamente via JPQL para evitar carregar a entidade. */
    @Modifying
    @Query("UPDATE Account a SET a.status = :status WHERE a.id = :id")
    int updateStatusById(@Param("id") UUID id, @Param("status") AccountStatus status);
}
