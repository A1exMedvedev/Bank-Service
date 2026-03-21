package ru.medvedev.lab1.domain.model.catalog;

import lombok.Getter;
import ru.medvedev.lab1.domain.exeptions.DomainValidationException;
import ru.medvedev.lab1.domain.exeptions.IncompatibleComponentException;
import ru.medvedev.lab1.domain.model.enums.ComponentType;

import java.math.BigDecimal;
import java.util.Map;

@Getter
public class Configuration {
    private final CarModel carModel;
    private final Map<ComponentType, Component> selectedComponents;
    private final BigDecimal totalPrice;

    public Configuration(CarModel carModel, Map<ComponentType, Component> selectedComponents) {
        this.carModel = carModel;
        this.selectedComponents = selectedComponents;
        validateRequiredComponents();
        validateCompatibility();
        this.totalPrice = calculateTotalPrice();
    }

    private void validateRequiredComponents() {
        carModel.baseConfiguration().keySet().forEach(type -> {
            if (!selectedComponents.containsKey(type)) {
                throw new DomainValidationException("Отсутствует обязательный узел: " + type);
            }
        });
    }

    private void validateCompatibility() {
        selectedComponents.values().forEach(component -> {
            if (!component.compatibleCarModels().contains(carModel.id())) {
                throw new IncompatibleComponentException(String.format("Узел '%s' несовместим с моделью %s %s", component.name(), carModel.brand(), carModel.modelName()));
            }
        });
    }

    private BigDecimal calculateTotalPrice() {
        BigDecimal componentsCost = selectedComponents.values().stream().map(Component::priceModifier).reduce(BigDecimal.ZERO, BigDecimal::add);
        return carModel.basePrice().add(componentsCost);
    }
}
