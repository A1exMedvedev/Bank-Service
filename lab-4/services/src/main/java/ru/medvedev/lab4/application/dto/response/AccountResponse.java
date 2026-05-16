package ru.medvedev.lab4.application.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(description = "Информация о счёте")
public record AccountResponse(

    @Schema(description = "ID счёта", example = "acc-1")
    String id,

    @Schema(description = "Баланс", example = "1000.00")
    BigDecimal balance,

    @Schema(description = "ID владельца", example = "user-1")
    String ownerId
) {}
