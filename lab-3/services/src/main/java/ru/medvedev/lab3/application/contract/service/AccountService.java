package ru.medvedev.lab3.application.contract.service;

import ru.medvedev.lab3.application.dto.response.AccountOperationResponse;
import ru.medvedev.lab3.application.dto.response.AccountResponse;

import java.math.BigDecimal;
import java.util.List;

public interface AccountService {

    AccountResponse createAccount(String ownerUserId, String accountId);

    AccountResponse getAccount(String accountId);

    List<AccountResponse> getAllAccounts();

    List<AccountResponse> getAccountsByUserId(String userId);

    void deposit(String accountId, BigDecimal amount);

    void withdraw(String accountId, BigDecimal amount);

    String transfer(String fromAccountId, String toAccountId, BigDecimal amount);

    List<AccountOperationResponse> getOperations(String accountId, String type);
}
