package ru.medvedev.lab1.application.contract.dto;

import java.time.LocalDateTime;

public record TestDriveDto(
        String id, String clientName, String carDescription, LocalDateTime startTime
) {}
