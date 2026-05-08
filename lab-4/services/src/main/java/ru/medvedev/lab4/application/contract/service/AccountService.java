package ru.medvedev.lab4.application.contract.service;

import ru.medvedev.lab4.application.dto.response.AccountOperationResponse;
import ru.medvedev.lab4.application.dto.response.AccountResponse;

import java.math.BigDecimal;
import java.util.List;

public interface AccountService {

    AccountResponse createAccount(String ownerUserId, String accountId);

    AccountResponse createAccountForLogin(String ownerLogin, String accountId);

    AccountResponse getAccount(String accountId);

    AccountResponse getAccountForLogin(String ownerLogin, String accountId);

    List<AccountResponse> getAllAccounts();

    List<AccountResponse> getAccountsByUserId(String userId);

    List<AccountResponse> getAccountsByLogin(String login);

    void deposit(String accountId, BigDecimal amount);

    void depositForLogin(String ownerLogin, String accountId, BigDecimal amount);

    void withdraw(String accountId, BigDecimal amount);

    void withdrawForLogin(String ownerLogin, String accountId, BigDecimal amount);

    String transfer(String fromAccountId, String toAccountId, BigDecimal amount);

    String transferForLogin(String ownerLogin, String fromAccountId, String toAccountId, BigDecimal amount);

    List<AccountOperationResponse> getOperations(String accountId, String type);
}
