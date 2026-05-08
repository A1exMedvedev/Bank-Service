package ru.medvedev.lab4.infrastructure.repository;

import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Repository;
import ru.medvedev.lab4.application.abstraction.repository.UserRepository;
import ru.medvedev.lab4.domain.model.users.User;
import ru.medvedev.lab4.infrastructure.entity.UserEntity;
import ru.medvedev.lab4.infrastructure.jpa.UserJpaRepository;
import ru.medvedev.lab4.infrastructure.jpa.UserSpecifications;
import ru.medvedev.lab4.infrastructure.mapper.EntityMapper;

import java.util.List;
import java.util.Optional;


@Repository
@RequiredArgsConstructor
public class UserRepositoryImpl implements UserRepository {

    private final UserJpaRepository jpa;

    @Override
    public Optional<User> findById(String id) {
        return jpa.findById(id).map(EntityMapper::toDomain);
    }

    @Override
    public Optional<User> findByLogin(String login) {
        return jpa.findByLogin(login).map(EntityMapper::toDomain);
    }

    @Override
    public boolean existsById(String id) {
        return jpa.existsById(id);
    }

    @Override
    public boolean existsByLogin(String login) {
        return jpa.existsByLogin(login);
    }

    @Override
    public void save(User user) {
        UserEntity entity = jpa.findById(user.getId()).orElse(null);
        if (entity == null) {
            entity = EntityMapper.toEntity(user);
        } else {
            entity.setLogin(user.getLogin());
            if (user.getPasswordHash() != null) {
                entity.setPasswordHash(user.getPasswordHash());
            }
            entity.setFullName(user.getFullName());
            entity.setAge(user.getAge());
            entity.setGender(user.getGender());
            entity.setHairColor(user.getHairColor());
            if (user.getRole() != null) {
                entity.setRole(user.getRole());
            }
        }
        jpa.save(entity);
    }

    @Override
    public List<User> findAllByFilters(String hairColor, String gender) {
        Specification<UserEntity> spec = Specification
            .where(UserSpecifications.fetchFriends())
            .and(UserSpecifications.hasHairColor(hairColor))
            .and(UserSpecifications.hasGender(gender));

        return jpa.findAll(spec).stream()
            .map(EntityMapper::toDomain)
            .toList();
    }

    @Override
    public List<User> findFriendsByUserId(String userId) {
        return jpa.findFriendsByUserId(userId).stream()
            .map(EntityMapper::toDomain)
            .toList();
    }

    @Override
    public boolean existsFriendship(String userId, String friendId) {
        return jpa.findById(userId)
            .map(u -> u.getFriends().stream().anyMatch(f -> f.getId().equals(friendId)))
            .orElse(false);
    }

    @Override
    public void addFriendship(String userId, String friendId) {
        UserEntity user = jpa.findById(userId).orElseThrow();
        UserEntity friend = jpa.findById(friendId).orElseThrow();
        user.getFriends().add(friend);
        jpa.save(user);
    }

    @Override
    public void removeFriendship(String userId, String friendId) {
        UserEntity user = jpa.findById(userId).orElseThrow();
        user.getFriends().removeIf(f -> f.getId().equals(friendId));
        jpa.save(user);
    }
}
