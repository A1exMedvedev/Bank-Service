package ru.medvedev.lab1.domain.model.order.state.instock;

import ru.medvedev.lab1.domain.model.order.InStockOrder;

public class PaidInStockState extends InStockOrderState {
    @Override
    public void readyForPickup(InStockOrder order) {
        order.setState(new ReadyForPickupInStockState());
    }

    @Override
    public String getName() {
        return "Оплачен";
    }
}
