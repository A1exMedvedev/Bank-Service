package ru.medvedev.lab1.application.abstraction.repository;

import ru.medvedev.lab1.domain.model.users.User;

import java.util.List;
import java.util.Optional;

public interface UserRepository {
    Optional<User> findById(String id);

    List<User> findAll();

    void save(User entity);

    void deleteById(String id);
}
