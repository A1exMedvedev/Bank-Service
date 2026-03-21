package ru.medvedev.lab1.domain.model.order.state.instock;

import ru.medvedev.lab1.domain.model.order.InStockOrder;

public class AwaitingPaymentInStockState extends InStockOrderState {
    @Override
    public void pay(InStockOrder order) {
        order.setState(new PaidInStockState());
    }

    @Override
    public void cancel(InStockOrder order) {
        order.setState(new CancelledInStockState());
    }

    @Override
    public String getName() {
        return "Ожидает оплаты";
    }
}
