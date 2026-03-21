package ru.medvedev.lab1.application.contract.dto;

public record OrderDto(
        String id, String carDescription, String clientName, String managerName, String status
) {}
