package ru.medvedev.lab1.domain.model.users;

public record ShowroomManager(
        String id,
        String fullName
) implements User {
}
