package ru.medvedev.lab1.application.contract.dto;

import java.math.BigDecimal;

public record CarDto(
        String id, String brand, String model, BigDecimal price,
        String bodyType, String fuelType, Integer powerHp, Double engineVolumeLiters,
        String transmission, String driveType, String color,
        boolean isAvailableForTestDrive
) {}
