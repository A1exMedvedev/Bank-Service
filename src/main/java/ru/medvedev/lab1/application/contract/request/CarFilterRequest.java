package ru.medvedev.lab1.application.contract.request;

import java.math.BigDecimal;

public record CarFilterRequest(
        BigDecimal price,
        String brand,
        String model,
        String bodyType,
        String fuelType,
        Integer minPowerHp,
        String transmission,
        String driveType,
        String color
) {
}
