package ru.medvedev.lab1.domain.model.order.state.custom;

import ru.medvedev.lab1.domain.model.order.CustomOrder;

public class CreatedCustomState extends CustomOrderState {
    @Override
    public void approveByWarehouse(CustomOrder order) {
        order.setState(new WarehouseApprovedCustomState());
    }

    @Override
    public void cancel(CustomOrder order) {
        order.setState(new CancelledCustomState());
    }

    @Override
    public String getName() {
        return "Оформлен";
    }
}
