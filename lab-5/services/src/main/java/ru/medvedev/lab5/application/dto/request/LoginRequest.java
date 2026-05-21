package ru.medvedev.lab5.application.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Запрос на вход")
public record LoginRequest(
    @Schema(example = "boss")
    @NotBlank
    String login,

    @Schema(example = "boss")
    @NotBlank
    String password
) {}
