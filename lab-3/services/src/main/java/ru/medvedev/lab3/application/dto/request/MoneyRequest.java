package ru.medvedev.lab3.application.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

@Schema(description = "Запрос на пополнение или снятие")
public record MoneyRequest(

    @Schema(description = "Сумма операции", example = "100.00")
    @NotNull(message = "amount обязателен")
    @DecimalMin(value = "0.01", message = "Сумма должна быть положительной")
    BigDecimal amount
) {}
