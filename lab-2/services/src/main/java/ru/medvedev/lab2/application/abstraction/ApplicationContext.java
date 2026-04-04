package ru.medvedev.lab2.application.abstraction;

import ru.medvedev.lab2.application.abstraction.repository.AccountRepository;
import ru.medvedev.lab2.application.abstraction.repository.UserRepository;

public interface ApplicationContext {
    UserRepository users();

    AccountRepository accounts();

    TransactionManager transactionManager();
}
