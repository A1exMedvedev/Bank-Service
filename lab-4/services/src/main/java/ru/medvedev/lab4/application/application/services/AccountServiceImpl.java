package ru.medvedev.lab4.application.application.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.medvedev.lab4.application.abstraction.repository.AccountRepository;
import ru.medvedev.lab4.application.abstraction.repository.UserRepository;
import ru.medvedev.lab4.application.contract.service.AccountService;
import ru.medvedev.lab4.application.dto.response.AccountOperationResponse;
import ru.medvedev.lab4.application.dto.response.AccountResponse;
import ru.medvedev.lab4.application.mapper.DtoMapper;
import ru.medvedev.lab4.domain.exception.DomainValidationException;
import ru.medvedev.lab4.domain.exception.EntityNotFoundException;
import ru.medvedev.lab4.domain.exception.ForbiddenException;
import ru.medvedev.lab4.domain.exception.InsufficientBalanceException;
import ru.medvedev.lab4.domain.model.accounts.Account;
import ru.medvedev.lab4.domain.model.accounts.AccountOperation;
import ru.medvedev.lab4.domain.model.accounts.OperationType;
import ru.medvedev.lab4.domain.model.users.User;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class AccountServiceImpl implements AccountService {

    private final UserRepository userRepo;
    private final AccountRepository accountRepo;

    @Override
    public AccountResponse createAccount(String ownerUserId, String accountId) {
        if (!userRepo.existsById(ownerUserId)) {
            throw new EntityNotFoundException("Пользователь не найден: " + ownerUserId);
        }
        if (accountRepo.existsById(accountId)) {
            throw new DomainValidationException("Счёт с id=%s уже существует".formatted(accountId));
        }

        Account account = new Account(accountId, scale2(BigDecimal.ZERO), ownerUserId);
        accountRepo.save(account);
        return DtoMapper.toResponse(account);
    }

    @Override
    public AccountResponse createAccountForLogin(String ownerLogin, String accountId) {
        return createAccount(userIdByLogin(ownerLogin), accountId);
    }

    @Override
    @Transactional(readOnly = true)
    public AccountResponse getAccount(String accountId) {
        Account account = accountRepo.findById(accountId)
            .orElseThrow(() -> new EntityNotFoundException("Счёт не найден: " + accountId));
        return DtoMapper.toResponse(account);
    }

    @Override
    @Transactional(readOnly = true)
    public AccountResponse getAccountForLogin(String ownerLogin, String accountId) {
        Account account = requireOwnedByLogin(ownerLogin, accountId);
        return DtoMapper.toResponse(account);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AccountResponse> getAllAccounts() {
        return accountRepo.findAll().stream()
            .map(DtoMapper::toResponse)
            .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AccountResponse> getAccountsByUserId(String userId) {
        if (!userRepo.existsById(userId)) {
            throw new EntityNotFoundException("Пользователь не найден: " + userId);
        }
        return accountRepo.findByOwnerId(userId).stream()
            .map(DtoMapper::toResponse)
            .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AccountResponse> getAccountsByLogin(String login) {
        return getAccountsByUserId(userIdByLogin(login));
    }

    @Override
    public void deposit(String accountId, BigDecimal amount) {
        BigDecimal scaled = requirePositive(amount);

        Account account = accountRepo.findById(accountId)
            .orElseThrow(() -> new EntityNotFoundException("Счёт не найден: " + accountId));

        account.setBalance(scale2(account.getBalance().add(scaled)));
        accountRepo.save(account);

        AccountOperation op = new AccountOperation(
            UUID.randomUUID().toString(), OperationType.DEPOSIT,
            scaled, scale2(BigDecimal.ZERO), scaled,
            null, null, LocalDateTime.now(), accountId
        );
        accountRepo.saveOperation(op);
    }

    @Override
    public void depositForLogin(String ownerLogin, String accountId, BigDecimal amount) {
        requireOwnedByLogin(ownerLogin, accountId);
        deposit(accountId, amount);
    }

    @Override
    public void withdraw(String accountId, BigDecimal amount) {
        BigDecimal scaled = requirePositive(amount);

        Account account = accountRepo.findById(accountId)
            .orElseThrow(() -> new EntityNotFoundException("Счёт не найден: " + accountId));

        if (account.getBalance().compareTo(scaled) < 0) {
            throw InsufficientBalanceException.of(accountId, scaled, account.getBalance());
        }

        account.setBalance(scale2(account.getBalance().subtract(scaled)));
        accountRepo.save(account);

        AccountOperation op = new AccountOperation(
            UUID.randomUUID().toString(), OperationType.WITHDRAW,
            scaled.negate(), scale2(BigDecimal.ZERO), scaled,
            null, null, LocalDateTime.now(), accountId
        );
        accountRepo.saveOperation(op);
    }

    @Override
    public void withdrawForLogin(String ownerLogin, String accountId, BigDecimal amount) {
        requireOwnedByLogin(ownerLogin, accountId);
        withdraw(accountId, amount);
    }

    @Override
    public String transfer(String fromAccountId, String toAccountId, BigDecimal amount) {
        BigDecimal scaled = requirePositive(amount);

        Account from = accountRepo.findById(fromAccountId)
            .orElseThrow(() -> new EntityNotFoundException("Счёт не найден: " + fromAccountId));
        Account to = accountRepo.findById(toAccountId)
            .orElseThrow(() -> new EntityNotFoundException("Счёт не найден: " + toAccountId));

        int percent;
        if (from.getOwnerId().equals(to.getOwnerId())) {
            percent = 0;
        } else if (userRepo.existsFriendship(from.getOwnerId(), to.getOwnerId())) {
            percent = 3;
        } else {
            percent = 10;
        }

        BigDecimal commission = commissionAmount(scaled, percent);
        BigDecimal needed = scaled.add(commission);

        if (from.getBalance().compareTo(needed) < 0) {
            throw InsufficientBalanceException.of(fromAccountId, needed, from.getBalance());
        }

        from.setBalance(scale2(from.getBalance().subtract(needed)));
        to.setBalance(scale2(to.getBalance().add(scaled)));
        accountRepo.save(from);
        accountRepo.save(to);

        String transferId = UUID.randomUUID().toString();
        LocalDateTime now = LocalDateTime.now();

        AccountOperation out = new AccountOperation(
            UUID.randomUUID().toString(), OperationType.TRANSFER_OUT,
            scaled.negate().subtract(commission), commission, scaled,
            toAccountId, transferId, now, fromAccountId
        );
        AccountOperation in = new AccountOperation(
            UUID.randomUUID().toString(), OperationType.TRANSFER_IN,
            scaled, scale2(BigDecimal.ZERO), scaled,
            fromAccountId, transferId, now, toAccountId
        );

        accountRepo.saveOperation(out);
        accountRepo.saveOperation(in);
        return transferId;
    }

    @Override
    public String transferForLogin(String ownerLogin, String fromAccountId, String toAccountId, BigDecimal amount) {
        requireOwnedByLogin(ownerLogin, fromAccountId);
        return transfer(fromAccountId, toAccountId, amount);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AccountOperationResponse> getOperations(String accountId, String type) {
        if (!accountRepo.existsById(accountId)) {
            throw new EntityNotFoundException("Счёт не найден: " + accountId);
        }

        OperationType operationType = null;
        if (type != null && !type.isBlank()) {
            try {
                operationType = OperationType.valueOf(type.toUpperCase());
            } catch (IllegalArgumentException e) {
                throw new DomainValidationException(
                    "Неизвестный тип операции: " + type +
                    ". Допустимые: DEPOSIT, WITHDRAW, TRANSFER_OUT, TRANSFER_IN");
            }
        }

        return accountRepo.findOperations(accountId, operationType).stream()
            .map(DtoMapper::toResponse)
            .toList();
    }

    private String userIdByLogin(String login) {
        User user = userRepo.findByLogin(login)
            .orElseThrow(() -> new EntityNotFoundException("Локальный профиль не найден: " + login));
        return user.getId();
    }

    private Account requireOwnedByLogin(String login, String accountId) {
        String userId = userIdByLogin(login);
        Account account = accountRepo.findById(accountId)
            .orElseThrow(() -> new EntityNotFoundException("Счёт не найден: " + accountId));
        if (!account.getOwnerId().equals(userId)) {
            throw new ForbiddenException("Счёт не принадлежит текущему пользователю");
        }
        return account;
    }

    private BigDecimal requirePositive(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new DomainValidationException("Сумма должна быть положительной");
        }
        return scale2(amount);
    }

    private BigDecimal scale2(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal commissionAmount(BigDecimal amount, int percent) {
        if (percent == 0) return scale2(BigDecimal.ZERO);
        return amount
            .multiply(BigDecimal.valueOf(percent))
            .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }
}
