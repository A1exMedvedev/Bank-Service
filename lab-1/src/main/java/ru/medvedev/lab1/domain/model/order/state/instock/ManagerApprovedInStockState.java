package ru.medvedev.lab1.domain.model.order.state.instock;

import ru.medvedev.lab1.domain.model.order.InStockOrder;

public class ManagerApprovedInStockState extends InStockOrderState {
    @Override
    public void awaitPayment(InStockOrder order) {
        order.setState(new AwaitingPaymentInStockState());
    }

    @Override
    public void cancel(InStockOrder order) {
        order.setState(new CancelledInStockState());
    }

    @Override
    public String getName() {
        return "Согласован менеджером";
    }
}
