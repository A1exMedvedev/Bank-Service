package ru.medvedev.lab1.application.application.mapper;

import ru.medvedev.lab1.application.contract.dto.OrderDto;
import ru.medvedev.lab1.domain.model.order.CustomOrder;
import ru.medvedev.lab1.domain.model.order.InStockOrder;

public final class OrderMapper {
    private OrderMapper() {
    }

    public static OrderDto toDto(InStockOrder order) {
        return new OrderDto(
                order.getId(),
                order.getCar().getBrand() + " " + order.getCar().getModel(),
                order.getClient().fullName(),
                order.getManager().fullName(),
                order.getState().getName()
        );
    }

    public static OrderDto toDto(CustomOrder order) {
        return new OrderDto(
                order.getId(),
                order.getConfiguration().getCarModel().brand() + " " + order.getConfiguration().getCarModel().modelName(),
                order.getClient().fullName(),
                order.getManager().fullName(),
                order.getState().getName()
        );
    }
}
