package ru.medvedev.lab1.domain.model.catalog;

import ru.medvedev.lab1.domain.model.enums.ComponentType;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.Set;

public record Component(String id,
                        ComponentType type,
                        String name,
                        BigDecimal priceModifier,
                        Set<String> compatibleCarModels) {
}
