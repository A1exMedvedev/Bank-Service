package ru.medvedev.lab2.infrastructure.repository;

import java.util.List;
import java.util.Optional;

import org.hibernate.Session;
import ru.medvedev.lab2.application.abstraction.repository.UserRepository;
import ru.medvedev.lab2.domain.model.users.User;
import ru.medvedev.lab2.infrastructure.hibernate.SessionHolder;

public class HibernateUserRepository implements UserRepository {
    private final SessionHolder sessionHolder;

    public HibernateUserRepository(SessionHolder sessionHolder) {
        this.sessionHolder = sessionHolder;
    }

    @Override
    public Optional<User> findById(String id) {
        Session session = sessionHolder.session();
        return Optional.ofNullable(session.find(User.class, id));
    }

    @Override
    public Optional<User> findByLogin(String login) {
        Session session = sessionHolder.session();
        return session.createQuery("select u from User u where u.login = :login", User.class).setParameter("login",
                login).uniqueResultOptional();
    }

    @Override
    public List<User> findAll() {
        Session session = sessionHolder.session();
        return session.createQuery("select u from User u", User.class).list();
    }

    @Override
    public void save(User entity) {
        Session session = sessionHolder.session();
        session.merge(entity);
    }

    @Override
    public void deleteById(String id) {
        Session session = sessionHolder.session();
        User entity = session.find(User.class, id);
        if (entity != null) {
            session.remove(entity);
        }
    }
}
