package ru.medvedev.lab1.domain.model.order.state.custom;

import ru.medvedev.lab1.domain.exeptions.IllegalStateTransitionException;
import ru.medvedev.lab1.domain.model.order.CustomOrder;

public abstract class CustomOrderState {
    public void approveByWarehouse(CustomOrder order) {
        throw unsupported("Согласовать складом");
    }

    public void awaitPayment(CustomOrder order) {
        throw unsupported("Перевести в ожидание оплаты");
    }

    public void pay(CustomOrder order) {
        throw unsupported("Оплатить");
    }

    public void awaitDelivery(CustomOrder order) {
        throw unsupported("Ожидать доставки");
    }

    public void readyForPickup(CustomOrder order) {
        throw unsupported("Отметить как готовый к выдаче");
    }

    public void complete(CustomOrder order) {
        throw unsupported("Завершить заказ");
    }

    public void cancel(CustomOrder order) {
        throw unsupported("Отменить заказ");
    }

    public abstract String getName();

    protected IllegalStateTransitionException unsupported(String action) {
        return new IllegalStateTransitionException(
                String.format("Действие '%s' недоступно для заказа в статусе '%s'", action, getName())
        );
    }
}
