package ru.medvedev.lab1.domain.model.order.state.custom;

public class CancelledCustomState extends CustomOrderState {
    @Override
    public String getName() {
        return "Отменен";
    }
}
