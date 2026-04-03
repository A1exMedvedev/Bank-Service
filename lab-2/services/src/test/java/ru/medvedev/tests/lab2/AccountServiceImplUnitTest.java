package ru.medvedev.tests.lab2;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.medvedev.lab2.application.abstraction.ApplicationContext;
import ru.medvedev.lab2.application.abstraction.TransactionManager;
import ru.medvedev.lab2.application.abstraction.repository.AccountRepository;
import ru.medvedev.lab2.application.abstraction.repository.UserRepository;
import ru.medvedev.lab2.application.application.services.AccountServiceImpl;
import ru.medvedev.lab2.domain.exeptions.InsufficientBalanceException;
import ru.medvedev.lab2.domain.model.accounts.Account;
import ru.medvedev.lab2.domain.model.accounts.OperationType;
import ru.medvedev.lab2.domain.model.users.User;

public class AccountServiceImplUnitTest {
    private ApplicationContext context;
    private TransactionManager tx;
    private UserRepository users;
    private AccountRepository accounts;
    private AccountServiceImpl service;

    @BeforeEach
    void setUp() {
        context = mock(ApplicationContext.class);
        tx = mock(TransactionManager.class);
        users = mock(UserRepository.class);
        accounts = mock(AccountRepository.class);
        when(context.transactionManager()).thenReturn(tx);
        when(context.users()).thenReturn(users);
        when(context.accounts()).thenReturn(accounts);
        when(tx.inTransaction(any())).thenAnswer(inv -> {
            @SuppressWarnings("unchecked") var supplier = (java.util.function.Supplier<Object>) inv.getArgument(0);
            return supplier.get();
        });
        service = new AccountServiceImpl(context);
    }

    @Test
    void withdraw_shouldSaveUpdatedBalanceAndHistory_whenSufficientBalance() {
        User owner = new User("u1", "login", "Name", 20, "M", "Black");
        Account account = new Account("a1", new BigDecimal("100.00"), owner);
        when(accounts.findById("a1")).thenReturn(Optional.of(account));
        service.withdraw("a1", new BigDecimal("30.00"));
        assertEquals(new BigDecimal("70.00"), account.balance());
        assertEquals(1, account.operations().size());
        assertEquals(OperationType.WITHDRAW, account.operations().get(0).type());
        assertEquals(new BigDecimal("-30.00"), account.operations().get(0).delta());
        verify(accounts).save(account);
    }

    @Test
    void withdraw_shouldThrowDomainError_whenInsufficientBalance() {
        User owner = new User("u1", "login", "Name", 20, "M", "Black");
        Account account = new Account("a1", new BigDecimal("10.00"), owner);
        when(accounts.findById("a1")).thenReturn(Optional.of(account));
        assertThrows(InsufficientBalanceException.class, () -> service.withdraw("a1", new BigDecimal("30.00")));
        verify(accounts, never()).save(any());
    }

    @Test
    void deposit_shouldUpdateBalanceAndHistory() {
        User owner = new User("u1", "login", "Name", 20, "M", "Black");
        Account account = new Account("a1", new BigDecimal("10.00"), owner);
        when(accounts.findById("a1")).thenReturn(Optional.of(account));
        service.deposit("a1", new BigDecimal("5.00"));
        assertEquals(new BigDecimal("15.00"), account.balance());
        assertEquals(1, account.operations().size());
        assertEquals(OperationType.DEPOSIT, account.operations().get(0).type());
        assertEquals(new BigDecimal("5.00"), account.operations().get(0).delta());
        verify(accounts).save(account);
    }

    @Test
    void transfer_commission_shouldBe0_betweenOwnAccounts() {
        User owner = new User("u1", "login", "Name", 20, "M", "Black");
        Account from = new Account("a1", new BigDecimal("100.00"), owner);
        Account to = new Account("a2", new BigDecimal("0.00"), owner);
        when(accounts.findById("a1")).thenReturn(Optional.of(from));
        when(accounts.findById("a2")).thenReturn(Optional.of(to));
        String transferId = service.transfer("a1", "a2", new BigDecimal("10.00"));
        assertNotNull(transferId);
        assertEquals(new BigDecimal("90.00"), from.balance());
        assertEquals(new BigDecimal("10.00"), to.balance());
        assertEquals(1, from.operations().size());
        assertEquals(1, to.operations().size());
        assertEquals(new BigDecimal("0.00"), from.operations().get(0).commission());
        assertEquals(new BigDecimal("-10.00"), from.operations().get(0).delta());
    }

    @Test
    void transfer_commission_shouldBe3_toFriend() {
        User fromOwner = new User("u1", "login1", "Name1", 20, "M", "Black");
        User toOwner = new User("u2", "login2", "Name2", 20, "M", "Brown");
        fromOwner.addFriend(toOwner);
        Account from = new Account("a1", new BigDecimal("103.00"), fromOwner);
        Account to = new Account("a2", new BigDecimal("0.00"), toOwner);
        when(accounts.findById("a1")).thenReturn(Optional.of(from));
        when(accounts.findById("a2")).thenReturn(Optional.of(to));
        service.transfer("a1", "a2", new BigDecimal("100.00"));
        assertEquals(new BigDecimal("0.00"), from.balance());
        assertEquals(new BigDecimal("100.00"), to.balance());
        assertEquals(new BigDecimal("3.00"), from.operations().get(0).commission());
        assertEquals(new BigDecimal("-103.00"), from.operations().get(0).delta());
    }

    @Test
    void transfer_commission_shouldBe10_toOther() {
        User fromOwner = new User("u1", "login1", "Name1", 20, "M", "Black");
        User toOwner = new User("u2", "login2", "Name2", 20, "M", "Brown");
        Account from = new Account("a1", new BigDecimal("110.00"), fromOwner);
        Account to = new Account("a2", new BigDecimal("0.00"), toOwner);
        when(accounts.findById("a1")).thenReturn(Optional.of(from));
        when(accounts.findById("a2")).thenReturn(Optional.of(to));
        service.transfer("a1", "a2", new BigDecimal("100.00"));
        assertEquals(new BigDecimal("0.00"), from.balance());
        assertEquals(new BigDecimal("100.00"), to.balance());
        assertEquals(new BigDecimal("10.00"), from.operations().get(0).commission());
        assertEquals(new BigDecimal("-110.00"), from.operations().get(0).delta());
    }
}
