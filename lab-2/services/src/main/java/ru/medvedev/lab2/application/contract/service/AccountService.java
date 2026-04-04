package ru.medvedev.lab2.application.contract.service;

import java.math.BigDecimal;
import java.util.List;

import ru.medvedev.lab2.application.contract.dto.AccountDto;
import ru.medvedev.lab2.application.contract.dto.AccountOperationDto;

public interface AccountService {
    void createAccount(String ownerUserId, String accountId);

    AccountDto viewAccount(String accountId);

    void deposit(String accountId, BigDecimal amount);

    void withdraw(String accountId, BigDecimal amount);

    String transfer(String fromAccountId, String toAccountId, BigDecimal amount);

    List<AccountOperationDto> viewHistory(String accountId);
}
