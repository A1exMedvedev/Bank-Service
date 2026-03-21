package ru.medvedev.lab1.infrastructure.repository;

import ru.medvedev.lab1.application.abstraction.repository.UserRepository;
import ru.medvedev.lab1.domain.model.users.User;

import java.util.*;

public class InMemoryUserRepository implements UserRepository {
    private final Map<String, User> db = new HashMap<>();

    @Override
    public Optional<User> findById(String id) {
        return Optional.ofNullable(db.get(id));
    }

    @Override
    public List<User> findAll() {
        return new ArrayList<>(db.values());
    }

    @Override
    public void save(User entity) {
        db.put(entity.id(), entity);
    }

    @Override
    public void deleteById(String id) {
        db.remove(id);
    }
}
