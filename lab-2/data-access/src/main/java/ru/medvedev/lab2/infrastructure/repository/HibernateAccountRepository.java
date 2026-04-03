package ru.medvedev.lab2.infrastructure.repository;

import java.util.List;
import java.util.Optional;

import org.hibernate.Session;
import ru.medvedev.lab2.application.abstraction.repository.AccountRepository;
import ru.medvedev.lab2.domain.model.accounts.Account;
import ru.medvedev.lab2.infrastructure.hibernate.SessionHolder;

public class HibernateAccountRepository implements AccountRepository {
    private final SessionHolder sessionHolder;

    public HibernateAccountRepository(SessionHolder sessionHolder) {
        this.sessionHolder = sessionHolder;
    }

    @Override
    public Optional<Account> findById(String id) {
        Session session = sessionHolder.session();
        return Optional.ofNullable(session.find(Account.class, id));
    }

    @Override
    public List<Account> findByOwnerId(String ownerId) {
        Session session = sessionHolder.session();
        return session.createQuery("select a from Account a where a.owner.id = :ownerId", Account.class).setParameter("ownerId", ownerId).list();
    }

    @Override
    public void save(Account entity) {
        Session session = sessionHolder.session();
        session.merge(entity);
    }

    @Override
    public void deleteById(String id) {
        Session session = sessionHolder.session();
        Account entity = session.find(Account.class, id);
        if (entity != null) {
            session.remove(entity);
        }
    }
}
