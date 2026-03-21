package ru.medvedev.lab1.domain.model.users;

public record Client(
        String id,
        String fullName
) implements User {
}
