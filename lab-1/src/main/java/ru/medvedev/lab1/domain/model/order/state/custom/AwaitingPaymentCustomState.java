package ru.medvedev.lab1.domain.model.order.state.custom;

import ru.medvedev.lab1.domain.model.order.CustomOrder;

public class AwaitingPaymentCustomState extends CustomOrderState {
    @Override
    public void pay(CustomOrder order) {
        order.setState(new PaidCustomState());
    }

    @Override
    public void cancel(CustomOrder order) {
        order.setState(new CancelledCustomState());
    }

    @Override
    public String getName() {
        return "Ожидает оплаты";
    }
}
