package ru.medvedev.lab1.domain.model.order.state.instock;

public class CancelledInStockState extends InStockOrderState {
    @Override
    public String getName() { return "Отменен"; }
}
