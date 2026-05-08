package ru.medvedev.lab4.application.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

@Schema(description = "Запрос на перевод между счетами")
public record TransferRequest(

    @Schema(description = "ID счёта-отправителя", example = "acc-1")
    @NotBlank(message = "fromAccountId не может быть пустым")
    String fromAccountId,

    @Schema(description = "ID счёта-получателя", example = "acc-2")
    @NotBlank(message = "toAccountId не может быть пустым")
    String toAccountId,

    @Schema(description = "Сумма перевода", example = "50.00")
    @NotNull(message = "amount обязателен")
    @DecimalMin(value = "0.01", message = "Сумма должна быть положительной")
    BigDecimal amount
) {}
