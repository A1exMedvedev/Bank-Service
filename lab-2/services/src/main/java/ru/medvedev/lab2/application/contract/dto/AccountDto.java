package ru.medvedev.lab2.application.contract.dto;

import java.math.BigDecimal;

public record AccountDto(String id, BigDecimal balance, String ownerId) {
}
