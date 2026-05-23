package ru.medvedev.lab5.application.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Set;

@Schema(description = "Информация о пользователе")
public record UserResponse(

    @Schema(description = "ID пользователя", example = "user-1")
    String id,

    @Schema(description = "Логин", example = "ivan123")
    String login,

    @Schema(description = "Полное имя", example = "Иван Иванов")
    String fullName,

    @Schema(description = "Возраст", example = "25")
    int age,

    @Schema(description = "Пол", example = "MALE")
    String gender,

    @Schema(description = "Цвет волос", example = "BLACK")
    String hairColor,

    @Schema(description = "Роль", example = "CLIENT")
    String role,

    @Schema(description = "ID друзей")
    Set<String> friendIds
) {}
