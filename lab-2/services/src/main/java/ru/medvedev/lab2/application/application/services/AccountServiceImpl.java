package ru.medvedev.lab2.application.application.services;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import ru.medvedev.lab2.application.abstraction.ApplicationContext;
import ru.medvedev.lab2.application.contract.dto.AccountDto;
import ru.medvedev.lab2.application.contract.dto.AccountOperationDto;
import ru.medvedev.lab2.application.contract.service.AccountService;
import ru.medvedev.lab2.domain.exeptions.EntityConflictException;
import ru.medvedev.lab2.domain.exeptions.EntityNotFoundException;
import ru.medvedev.lab2.domain.exeptions.InsufficientBalanceException;
import ru.medvedev.lab2.domain.model.accounts.Account;
import ru.medvedev.lab2.domain.model.accounts.AccountOperation;
import ru.medvedev.lab2.domain.model.accounts.OperationType;
import ru.medvedev.lab2.domain.model.users.User;

public class AccountServiceImpl extends BaseService implements AccountService {
    public AccountServiceImpl(ApplicationContext context) {
        super(context);
    }

    @Override
    public void createAccount(String ownerUserId, String accountId) {
        context.transactionManager().inTransaction(() -> {
            User owner = context.users().findById(ownerUserId).orElseThrow(() -> new EntityNotFoundException(
                    "Владелец не найден: " + ownerUserId));
            if (context.accounts().findById(accountId).isPresent()) {
                throw new EntityConflictException("Счёт с id=" + accountId + " уже существует");
            }
            Account account = new Account(accountId, scale2(BigDecimal.ZERO), owner);
            context.accounts().save(account);
            return null;
        });
    }

    @Override
    public AccountDto viewAccount(String accountId) {
        return context.transactionManager().inTransaction(() -> {
            Account account = context.accounts().findById(accountId).orElseThrow(() -> new EntityNotFoundException(
                    "Счёт не найден: " + accountId));
            return new AccountDto(account.id(), account.balance(), account.owner().id());
        });
    }

    @Override
    public void deposit(String accountId, BigDecimal amount) {
        BigDecimal scaledAmount = requirePositiveAmount(amount);
        context.transactionManager().inTransaction(() -> {
            Account account = context.accounts().findById(accountId).orElseThrow(() -> new EntityNotFoundException(
                    "Счёт не найден: " + accountId));
            BigDecimal newBalance = account.balance().add(scaledAmount);
            account.setBalance(scale2(newBalance));
            AccountOperation op = new AccountOperation(UUID.randomUUID().toString(), OperationType.DEPOSIT,
                    scaledAmount, scale2(BigDecimal.ZERO), scaledAmount, null, null, LocalDateTime.now(), account);
            account.addOperation(op);
            context.accounts().save(account);
            return null;
        });
    }

    @Override
    public void withdraw(String accountId, BigDecimal amount) {
        BigDecimal scaledAmount = requirePositiveAmount(amount);
        context.transactionManager().inTransaction(() -> {
            Account account = context.accounts().findById(accountId).orElseThrow(() -> new EntityNotFoundException(
                    "Счёт не найден: " + accountId));
            if (account.balance().compareTo(scaledAmount) < 0) {
                throw InsufficientBalanceException.of(accountId, scaledAmount, account.balance());
            }
            BigDecimal newBalance = account.balance().subtract(scaledAmount);
            account.setBalance(scale2(newBalance));
            AccountOperation op = new AccountOperation(UUID.randomUUID().toString(), OperationType.WITHDRAW,
                    scaledAmount.negate(), scale2(BigDecimal.ZERO), scaledAmount, null, null, LocalDateTime.now(),
                    account);
            account.addOperation(op);
            context.accounts().save(account);
            return null;
        });
    }

    @Override
    public String transfer(String fromAccountId, String toAccountId, BigDecimal amount) {
        BigDecimal scaledAmount = requirePositiveAmount(amount);
        return context.transactionManager().inTransaction(() -> {
            Account from = context.accounts().findById(fromAccountId).orElseThrow(() -> new EntityNotFoundException(
                    "Счёт не найден: " + fromAccountId));
            Account to = context.accounts().findById(toAccountId).orElseThrow(() -> new EntityNotFoundException("Счёт" +
                    " не найден: " + toAccountId));
            User fromOwner = from.owner();
            User toOwner = to.owner();
            int percent;
            if (Objects.equals(fromOwner.id(), toOwner.id())) {
                percent = 0;
            } else if (fromOwner.isFriendWith(toOwner)) {
                percent = 3;
            } else {
                percent = 10;
            }
            BigDecimal commission = commissionAmount(scaledAmount, percent);
            BigDecimal needed = scaledAmount.add(commission);
            if (from.balance().compareTo(needed) < 0) {
                throw InsufficientBalanceException.of(fromAccountId, needed, from.balance());
            }
            BigDecimal fromNewBalance = from.balance().subtract(needed);
            BigDecimal toNewBalance = to.balance().add(scaledAmount);
            from.setBalance(scale2(fromNewBalance));
            to.setBalance(scale2(toNewBalance));
            String transferId = UUID.randomUUID().toString();
            LocalDateTime now = LocalDateTime.now();
            AccountOperation out = new AccountOperation(UUID.randomUUID().toString(), OperationType.TRANSFER_OUT,
                    scaledAmount.negate().subtract(commission), commission, scaledAmount, toAccountId, transferId,
                    now, from);
            AccountOperation in = new AccountOperation(UUID.randomUUID().toString(), OperationType.TRANSFER_IN,
                    scaledAmount, scale2(BigDecimal.ZERO), scaledAmount, fromAccountId, transferId, now, to);
            from.addOperation(out);
            to.addOperation(in);
            context.accounts().save(from);
            context.accounts().save(to);
            return transferId;
        });
    }

    @Override
    public List<AccountOperationDto> viewHistory(String accountId) {
        return context.transactionManager().inTransaction(() -> {
            Account account = context.accounts().findById(accountId).orElseThrow(() -> new EntityNotFoundException(
                    "Счёт не найден: " + accountId));
            return account.operations().stream().sorted(Comparator.comparing(AccountOperation::createdAt)).map(op -> new AccountOperationDto(op.id(), op.type(), op.delta(), op.commission(), op.baseAmount(), op.counterAccountId(), op.transferId(), op.createdAt())).toList();
        });
    }
}
