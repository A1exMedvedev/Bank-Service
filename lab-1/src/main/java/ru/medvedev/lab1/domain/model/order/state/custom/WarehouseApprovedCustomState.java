package ru.medvedev.lab1.domain.model.order.state.custom;

import ru.medvedev.lab1.domain.model.order.CustomOrder;

public class WarehouseApprovedCustomState extends CustomOrderState {
    @Override
    public void awaitPayment(CustomOrder order) {
        order.setState(new AwaitingPaymentCustomState());
    }

    @Override
    public void cancel(CustomOrder order) {
        order.setState(new CancelledCustomState());
    }

    @Override
    public String getName() {
        return "Согласован складом";
    }
}
