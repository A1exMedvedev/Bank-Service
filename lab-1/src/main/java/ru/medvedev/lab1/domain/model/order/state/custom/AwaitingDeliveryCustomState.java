package ru.medvedev.lab1.domain.model.order.state.custom;

import ru.medvedev.lab1.domain.model.order.CustomOrder;

public class AwaitingDeliveryCustomState extends CustomOrderState {
    @Override
    public void readyForPickup(CustomOrder order) {
        order.setState(new ReadyForPickupCustomState());
    }

    @Override
    public String getName() {
        return "Ожидает доставки автомобиля";
    }
}
