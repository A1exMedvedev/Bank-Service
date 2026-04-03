package ru.medvedev.lab2.infrastructure.transaction;

import java.util.function.Supplier;

import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import ru.medvedev.lab2.application.abstraction.TransactionManager;
import ru.medvedev.lab2.infrastructure.hibernate.SessionHolder;

public class HibernateTransactionManager implements TransactionManager {
    private final SessionFactory sessionFactory;
    private final SessionHolder sessionHolder;

    public HibernateTransactionManager(SessionFactory sessionFactory, SessionHolder sessionHolder) {
        this.sessionFactory = sessionFactory;
        this.sessionHolder = sessionHolder;
    }

    @Override
    public <T> T inTransaction(Supplier<T> action) {
        Session session = sessionFactory.openSession();
        sessionHolder.set(session);
        Transaction tx = session.beginTransaction();
        try {
            T result = action.get();
            tx.commit();
            return result;
        } catch (RuntimeException e) {
            tx.rollback();
            throw e;
        } finally {
            try {
                sessionHolder.clear();
            } finally {
                session.close();
            }
        }
    }
}
