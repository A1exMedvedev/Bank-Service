package ru.medvedev.lab2.infrastructure;

import ru.medvedev.lab2.application.abstraction.ApplicationContext;
import ru.medvedev.lab2.application.abstraction.TransactionManager;
import ru.medvedev.lab2.application.abstraction.repository.AccountRepository;
import ru.medvedev.lab2.application.abstraction.repository.UserRepository;
import ru.medvedev.lab2.infrastructure.config.DbConfig;
import ru.medvedev.lab2.infrastructure.hibernate.HibernateSessionFactoryProvider;
import ru.medvedev.lab2.infrastructure.hibernate.SessionHolder;
import ru.medvedev.lab2.infrastructure.repository.HibernateAccountRepository;
import ru.medvedev.lab2.infrastructure.repository.HibernateUserRepository;
import ru.medvedev.lab2.infrastructure.transaction.HibernateTransactionManager;

public class HibernateApplicationContext implements ApplicationContext, AutoCloseable {
    private final HibernateSessionFactoryProvider provider;
    private final SessionHolder sessionHolder;
    private final TransactionManager transactionManager;
    private final UserRepository userRepository;
    private final AccountRepository accountRepository;

    public HibernateApplicationContext() {
        this(DbConfig.loadFromResource("db/hibernate.properties"));
    }

    public HibernateApplicationContext(DbConfig dbConfig) {
        this.provider = new HibernateSessionFactoryProvider(dbConfig);
        this.sessionHolder = new SessionHolder();
        this.transactionManager = new HibernateTransactionManager(provider.sessionFactory(), sessionHolder);
        this.userRepository = new HibernateUserRepository(sessionHolder);
        this.accountRepository = new HibernateAccountRepository(sessionHolder);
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
