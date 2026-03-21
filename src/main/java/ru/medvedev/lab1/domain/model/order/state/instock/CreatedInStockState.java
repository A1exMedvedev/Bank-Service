package ru.medvedev.lab1.domain.model.order.state.instock;

import ru.medvedev.lab1.domain.model.order.InStockOrder;

public class CreatedInStockState extends InStockOrderState {
    @Override
    public void approveByManager(InStockOrder order) {
        order.setState(new ManagerApprovedInStockState());
    }

    @Override
    public void cancel(InStockOrder order) {
        order.setState(new CancelledInStockState());
    }

    @Override
    public String getName() {
        return "Оформлен";
    }
}
