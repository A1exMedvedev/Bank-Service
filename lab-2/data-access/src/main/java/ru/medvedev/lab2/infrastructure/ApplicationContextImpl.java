package ru.medvedev.lab2.infrastructure;

import ru.medvedev.lab2.application.abstraction.ApplicationContext;
import ru.medvedev.lab2.application.abstraction.TransactionManager;
import ru.medvedev.lab2.application.abstraction.repository.AccountRepository;
import ru.medvedev.lab2.application.abstraction.repository.UserRepository;
import ru.medvedev.lab2.infrastructure.config.DbConfig;
import ru.medvedev.lab2.infrastructure.hibernate.SessionFactoryProviderImpl;
import ru.medvedev.lab2.infrastructure.hibernate.SessionHolder;
import ru.medvedev.lab2.infrastructure.repository.AccountRepositoryImpl;
import ru.medvedev.lab2.infrastructure.repository.UserRepositoryImpl;
import ru.medvedev.lab2.infrastructure.transaction.TransactionManagerImpl;

public class ApplicationContextImpl implements ApplicationContext, AutoCloseable {
    private final SessionFactoryProviderImpl provider;
    private final SessionHolder sessionHolder;
    private final TransactionManager transactionManager;
    private final UserRepository userRepository;
    private final AccountRepository accountRepository;

    public ApplicationContextImpl() {
        this(DbConfig.loadFromResource("db/hibernate.properties"));
    }

    public ApplicationContextImpl(DbConfig dbConfig) {
        this.provider = new SessionFactoryProviderImpl(dbConfig);
        this.sessionHolder = new SessionHolder();
        this.transactionManager = new TransactionManagerImpl(provider.sessionFactory(), sessionHolder);
        this.userRepository = new UserRepositoryImpl(sessionHolder);
        this.accountRepository = new AccountRepositoryImpl(sessionHolder);
    }

    @Override
    public UserRepository users() {
        return userRepository;
    }

    @Override
    public AccountRepository accounts() {
        return accountRepository;
    }

    @Override
    public TransactionManager transactionManager() {
        return transactionManager;
    }

    @Override
    public void close() {
        provider.close();
    }
}
