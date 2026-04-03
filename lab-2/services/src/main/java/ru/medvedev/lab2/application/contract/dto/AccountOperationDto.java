package ru.medvedev.lab2.application.contract.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import ru.medvedev.lab2.domain.model.accounts.OperationType;

public record AccountOperationDto(String id, OperationType type, BigDecimal delta, BigDecimal commission,
                                  BigDecimal baseAmount, String counterAccountId, String transferId,
                                  LocalDateTime createdAt) {
}
