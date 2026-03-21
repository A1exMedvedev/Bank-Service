package ru.medvedev.lab1.domain.model.order.state.instock;

import ru.medvedev.lab1.domain.exeptions.IllegalStateTransitionException;
import ru.medvedev.lab1.domain.model.order.InStockOrder;

public abstract class InStockOrderState {
    public void approveByManager(InStockOrder order) {
        throw unsupported("Согласовать менеджером");
    }

    public void awaitPayment(InStockOrder order) {
        throw unsupported("Перевести в ожидание оплаты");
    }

    public void pay(InStockOrder order) {
        throw unsupported("Оплатить");
    }

    public void readyForPickup(InStockOrder order) {
        throw unsupported("Отметить как готовый к выдаче");
    }

    public void complete(InStockOrder order) {
        throw unsupported("Завершить заказ");
    }

    public void cancel(InStockOrder order) {
        throw unsupported("Отменить заказ");
    }

    public abstract String getName();

    protected IllegalStateTransitionException unsupported(String action) {
        return new IllegalStateTransitionException(
                String.format("Действие '%s' недоступно для заказа в статусе '%s'", action, getName())
        );
    }
}
