package ru.medvedev.lab4.application.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Ответ с JWT-токеном")
public record LoginResponse(
    @Schema(description = "JWT для заголовка Authorization: Bearer ...")
    String accessToken,
    @Schema(description = "Срок жизни токена в секундах")
    long expiresIn,
    @Schema(description = "Тип токена", example = "Bearer")
    String tokenType
) {}
