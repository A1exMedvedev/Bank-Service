package ru.medvedev.lab3.application.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Запрос на создание счёта")
public record CreateAccountRequest(

    @Schema(description = "Уникальный идентификатор счёта", example = "acc-1")
    @NotBlank(message = "accountId не может быть пустым")
    String accountId,

    @Schema(description = "ID владельца", example = "user-1")
    @NotBlank(message = "ownerUserId не может быть пустым")
    String ownerUserId
) {}
