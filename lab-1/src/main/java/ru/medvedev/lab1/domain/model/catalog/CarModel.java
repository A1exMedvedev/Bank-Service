package ru.medvedev.lab1.domain.model.catalog;

import ru.medvedev.lab1.domain.model.enums.ComponentType;

import java.math.BigDecimal;
import java.util.Map;

public record CarModel(String id,
                       String brand,
                       String modelName,
                       BigDecimal basePrice,
                       Map<ComponentType, Component> baseConfiguration) {
}
