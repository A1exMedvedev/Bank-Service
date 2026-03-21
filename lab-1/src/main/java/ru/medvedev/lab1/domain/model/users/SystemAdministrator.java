package ru.medvedev.lab1.domain.model.users;

public record SystemAdministrator(
        String id,
        String fullName
) implements User {
}
