package ru.medvedev.lab1.domain.model.order.state.custom;

import ru.medvedev.lab1.domain.model.order.CustomOrder;

public class PaidCustomState extends CustomOrderState {
    @Override
    public void awaitDelivery(CustomOrder order) {
        order.setState(new AwaitingDeliveryCustomState());
    }

    @Override
    public String getName() {
        return "Оплачен";
    }
}
