package ru.medvedev.lab1.domain.model.order.state.instock;

import ru.medvedev.lab1.domain.model.order.InStockOrder;

public class ReadyForPickupInStockState extends InStockOrderState {
    @Override
    public void complete(InStockOrder order) {
        order.setState(new CompletedInStockState());
    }

    @Override
    public String getName() {
        return "Автомобиль готов к выдаче";
    }
}
