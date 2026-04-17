package ru.medvedev.lab3.application.abstraction.repository;

import ru.medvedev.lab3.domain.model.accounts.Account;
import ru.medvedev.lab3.domain.model.accounts.AccountOperation;
import ru.medvedev.lab3.domain.model.accounts.OperationType;

import java.util.List;
import java.util.Optional;

public interface AccountRepository {

    Optional<Account> findById(String id);

    boolean existsById(String id);

    void save(Account account);

    List<Account> findAll();

    List<Account> findByOwnerId(String ownerId);

    void saveOperation(AccountOperation operation);

    List<AccountOperation> findOperations(String accountId, OperationType type);
}
