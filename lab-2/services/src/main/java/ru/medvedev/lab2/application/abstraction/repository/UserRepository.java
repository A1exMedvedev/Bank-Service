package ru.medvedev.lab2.application.abstraction.repository;

import java.util.List;
import java.util.Optional;

import ru.medvedev.lab2.domain.model.users.User;

public interface UserRepository {
    Optional<User> findById(String id);

    Optional<User> findByLogin(String login);

    List<User> findAll();

    void save(User entity);

    void deleteById(String id);
}
