package ru.medvedev.lab3.infrastructure.jpa;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ru.medvedev.lab3.infrastructure.entity.UserEntity;

import java.util.List;
import java.util.Optional;


public interface UserJpaRepository extends JpaRepository<UserEntity, String> {

    @EntityGraph(attributePaths = "friends")
    Optional<UserEntity> findById(String id);

    @Query("""
        SELECT DISTINCT u FROM UserEntity u
        LEFT JOIN FETCH u.friends
        WHERE (:hairColor IS NULL OR u.hairColor = :hairColor)
          AND (:gender IS NULL OR u.gender = :gender)
        """)
    List<UserEntity> findAllByFilters(@Param("hairColor") String hairColor,
                                      @Param("gender") String gender);

    @Query("""
        SELECT DISTINCT f FROM UserEntity u
        JOIN u.friends f
        LEFT JOIN FETCH f.friends
        WHERE u.id = :userId
        """)
    List<UserEntity> findFriendsByUserId(@Param("userId") String userId);
}
