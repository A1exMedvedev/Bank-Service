package ru.medvedev.lab1.application.contract.request;

import java.util.Map;

public record CustomOrderRequest(
        String carModelId,
        Map<String, String> selectedComponentIds
) {
}
