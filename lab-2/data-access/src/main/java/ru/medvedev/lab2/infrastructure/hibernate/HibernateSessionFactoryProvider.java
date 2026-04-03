package ru.medvedev.lab2.infrastructure.hibernate;

import java.util.Properties;

import org.hibernate.SessionFactory;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import ru.medvedev.lab2.domain.model.accounts.Account;
import ru.medvedev.lab2.domain.model.accounts.AccountOperation;
import ru.medvedev.lab2.domain.model.users.User;
import ru.medvedev.lab2.infrastructure.config.DbConfig;

public class HibernateSessionFactoryProvider {
    private final SessionFactory sessionFactory;

    public HibernateSessionFactoryProvider(DbConfig dbConfig) {
        Properties hibernateSettings = dbConfig.hibernateSettings();
        StandardServiceRegistry serviceRegistry =
                new StandardServiceRegistryBuilder().applySettings(hibernateSettings).build();
        MetadataSources sources =
                new MetadataSources(serviceRegistry).addAnnotatedClass(User.class).addAnnotatedClass(Account.class).addAnnotatedClass(AccountOperation.class);
        this.sessionFactory = sources.buildMetadata().buildSessionFactory();
    }

    public SessionFactory sessionFactory() {
        return sessionFactory;
    }

    public void close() {
        if (sessionFactory != null && !sessionFactory.isClosed()) {
            sessionFactory.close();
        }
    }
}
