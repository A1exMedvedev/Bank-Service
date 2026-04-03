package ru.medvedev.lab2;

import ru.medvedev.lab2.application.application.services.AccountServiceImpl;
import ru.medvedev.lab2.application.application.services.UserServiceImpl;
import ru.medvedev.lab2.application.contract.service.AccountService;
import ru.medvedev.lab2.application.contract.service.UserService;
import ru.medvedev.lab2.console.BankingConsoleApp;
import ru.medvedev.lab2.infrastructure.HibernateApplicationContext;

public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        HibernateApplicationContext context = new HibernateApplicationContext();
        Runtime.getRuntime().addShutdownHook(new Thread(context::close, "shutdown-hook"));
        UserService userService = new UserServiceImpl(context);
        AccountService accountService = new AccountServiceImpl(context);
        BankingConsoleApp app = new BankingConsoleApp(userService, accountService);
        app.run();
    }
}
