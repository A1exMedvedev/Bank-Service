package ru.medvedev.lab5.application.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;


@Schema(description = "Запрос на создание пользователя")
public record CreateUserRequest(

    @Schema(description = "Уникальный идентификатор", example = "user-1")
    @NotBlank(message = "id не может быть пустым")
    String id,

    @Schema(description = "Логин", example = "ivan123")
    @NotBlank(message = "login не может быть пустым")
    String login,

    @Schema(description = "Пароль", example = "password123")
    @NotBlank(message = "password не может быть пустым")
    @Size(min = 4, message = "Пароль должен быть минимум 4 символа")
    String password,

    @Schema(description = "Полное имя", example = "Иван Иванов")
    @NotBlank(message = "fullName не может быть пустым")
    String fullName,

    @Schema(description = "Возраст", example = "25")
    @NotNull(message = "age обязателен")
    @Min(value = 1, message = "Возраст должен быть >= 1")
    Integer age,

    @Schema(description = "Пол", example = "MALE")
    String gender,

    @Schema(description = "Цвет волос", example = "BLACK")
    String hairColor
) {}
