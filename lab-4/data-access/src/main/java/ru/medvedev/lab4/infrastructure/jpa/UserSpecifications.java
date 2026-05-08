package ru.medvedev.lab4.infrastructure.jpa;

import jakarta.persistence.criteria.JoinType;
import org.springframework.data.jpa.domain.Specification;
import ru.medvedev.lab4.infrastructure.entity.UserEntity;

public final class UserSpecifications {

    private UserSpecifications() {}

    public static Specification<UserEntity> hasHairColor(String hairColor) {
        if (hairColor == null || hairColor.isBlank()) return null;
        return (root, query, cb) -> cb.equal(root.get("hairColor"), hairColor);
    }

    public static Specification<UserEntity> hasGender(String gender) {
        if (gender == null || gender.isBlank()) return null;
        return (root, query, cb) -> cb.equal(root.get("gender"), gender);
    }

    public static Specification<UserEntity> fetchFriends() {
        return (root, query, cb) -> {
            if (query.getResultType() != Long.class && query.getResultType() != long.class) {
                root.fetch("friends", JoinType.LEFT);
                query.distinct(true);
            }
            return null;
        };
    }
}
