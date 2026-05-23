package ru.medvedev.lab5.infrastructure.repository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import ru.medvedev.lab5.application.abstraction.repository.AccountRepository;
import ru.medvedev.lab5.domain.model.accounts.Account;
import ru.medvedev.lab5.domain.model.accounts.AccountOperation;
import ru.medvedev.lab5.domain.model.accounts.OperationType;
import ru.medvedev.lab5.infrastructure.entity.AccountEntity;
import ru.medvedev.lab5.infrastructure.entity.AccountOperationEntity;
import ru.medvedev.lab5.infrastructure.jpa.AccountJpaRepository;
import ru.medvedev.lab5.infrastructure.jpa.AccountOperationJpaRepository;
import ru.medvedev.lab5.infrastructure.mapper.EntityMapper;

import java.util.List;
import java.util.Optional;


@Repository
@RequiredArgsConstructor
public class AccountRepositoryImpl implements AccountRepository {

    private final AccountJpaRepository accountJpa;
    private final AccountOperationJpaRepository operationJpa;

    @Override
    public Optional<Account> findById(String id) {
        return accountJpa.findById(id).map(EntityMapper::toDomain);
    }

    @Override
    public boolean existsById(String id) {
        return accountJpa.existsById(id);
    }

    @Override
    public void save(Account account) {
        AccountEntity entity = EntityMapper.toEntity(account);
        accountJpa.save(entity);
    }

    @Override
    public List<Account> findAll() {
        return accountJpa.findAll().stream()
            .map(EntityMapper::toDomain)
            .toList();
    }

    @Override
    public List<Account> findByOwnerId(String ownerId) {
        return accountJpa.findByOwnerId(ownerId).stream()
            .map(EntityMapper::toDomain)
            .toList();
    }

    @Override
    public void saveOperation(AccountOperation operation) {
        AccountOperationEntity entity = EntityMapper.toEntity(operation);
        operationJpa.save(entity);
    }

    @Override
    public List<AccountOperation> findOperations(String accountId, OperationType type) {
        return operationJpa.findByAccountIdAndOptionalType(accountId, EntityMapper.toEntity(type)).stream()
            .map(EntityMapper::toDomain)
            .toList();
    }
}
