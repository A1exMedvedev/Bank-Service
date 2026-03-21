package ru.medvedev.lab1.domain.model.users;

public record WarehouseAdministrator(
        String id,
        String fullName
) implements User {
}
