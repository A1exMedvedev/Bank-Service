package ru.medvedev.lab1.domain.model.order.state.custom;

public class CompletedCustomState extends CustomOrderState {
    @Override
    public String getName() {
        return "Завершен";
    }
}
