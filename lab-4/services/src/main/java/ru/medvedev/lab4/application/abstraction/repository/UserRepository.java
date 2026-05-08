package ru.medvedev.lab4.application.abstraction.repository;

import ru.medvedev.lab4.domain.model.users.User;

import java.util.List;
import java.util.Optional;


public interface UserRepository {

    Optional<User> findById(String id);

    Optional<User> findByLogin(String login);

    boolean existsById(String id);

    boolean existsByLogin(String login);

    void save(User user);

    List<User> findAllByFilters(String hairColor, String gender);

    List<User> findFriendsByUserId(String userId);

    boolean existsFriendship(String userId, String friendId);

    void addFriendship(String userId, String friendId);

    void removeFriendship(String userId, String friendId);
}
