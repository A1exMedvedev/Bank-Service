package ru.medvedev.lab2.application.abstraction.repository;

import java.util.List;
import java.util.Optional;

import ru.medvedev.lab2.domain.model.accounts.Account;

public interface AccountRepository {
    Optional<Account> findById(String id);

    List<Account> findByOwnerId(String ownerId);

    void save(Account entity);

    void deleteById(String id);
}
