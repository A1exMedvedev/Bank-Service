package ru.medvedev.lab5.application.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Ответ с ошибкой")
public record ErrorResponse(

    @Schema(description = "HTTP-статус", example = "400")
    int status,

    @Schema(description = "Сообщение об ошибке", example = "Некорректные данные")
    String message
) {}
