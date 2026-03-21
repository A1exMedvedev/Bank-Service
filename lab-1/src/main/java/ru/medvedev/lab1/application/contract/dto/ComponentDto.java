package ru.medvedev.lab1.application.contract.dto;

import java.math.BigDecimal;
import java.util.Set;

public record ComponentDto(String id, String type, String name, BigDecimal priceModifier,
                           Set<String> compatibleCarModels) {
}
