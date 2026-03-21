package ru.medvedev.lab1.domain.model.order.state.custom;

import ru.medvedev.lab1.domain.model.order.CustomOrder;

public class ReadyForPickupCustomState extends CustomOrderState {
    @Override
    public void complete(CustomOrder order) {
        order.setState(new CompletedCustomState());
    }

    @Override
    public String getName() {
        return "Автомобиль готов к выдаче";
    }
}
