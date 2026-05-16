package ru.medvedev.lab4.infrastructure.jpa;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.medvedev.lab4.infrastructure.entity.UserEntity;

import java.util.List;
import java.util.Optional;

public interface UserJpaRepository extends JpaRepository<UserEntity, String>,
        JpaSpecificationExecutor<UserEntity> {

    @EntityGraph(attributePaths = "friends")
    Optional<UserEntity> findById(String id);

    Optional<UserEntity> findByLogin(String login);

    boolean existsByLogin(String login);

    @Query("""
        SELECT DISTINCT f FROM UserEntity u
        JOIN u.friends f
        LEFT JOIN FETCH f.friends
        WHERE u.id = :userId
        """)
    List<UserEntity> findFriendsByUserId(@Param("userId") String userId);
}
