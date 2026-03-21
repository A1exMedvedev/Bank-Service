package ru.medvedev.lab1.application.application.mapper;

import ru.medvedev.lab1.application.contract.dto.ComponentDto;
import ru.medvedev.lab1.domain.model.catalog.Component;

public final class ComponentMapper {
    private ComponentMapper() {
    }

    public static ComponentDto toDto(Component component) {
        return new ComponentDto(component.id(),
                component.type().toString(),
                component.name(),
                component.priceModifier(),
                component.compatibleCarModels()
        );
    }
}
