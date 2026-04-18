package ru.medvedev.lab3.application.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Schema(description = "Информация об операции по счёту")
public record AccountOperationResponse(

    @Schema(description = "ID операции")
    String id,

    @Schema(description = "Тип операции", example = "DEPOSIT")
    String type,

    @Schema(description = "Изменение баланса", example = "100.00")
    BigDecimal delta,

    @Schema(description = "Комиссия", example = "0.00")
    BigDecimal commission,

    @Schema(description = "Базовая сумма", example = "100.00")
    BigDecimal baseAmount,

    @Schema(description = "ID контрагентского счёта")
    String counterAccountId,

    @Schema(description = "ID трансфера")
    String transferId,

    @Schema(description = "Дата и время операции")
    LocalDateTime createdAt,

    @Schema(description = "ID счёта")
    String accountId
) {}
