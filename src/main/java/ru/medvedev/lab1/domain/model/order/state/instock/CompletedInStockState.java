package ru.medvedev.lab1.domain.model.order.state.instock;

public class CompletedInStockState extends InStockOrderState {
    @Override
    public String getName() { return "Завершен"; }
}
