package ru.medvedev.lab1.domain.model.order;

import lombok.Getter;
import lombok.Setter;
import ru.medvedev.lab1.domain.exeptions.IllegalStateTransitionException;
import ru.medvedev.lab1.domain.model.catalog.Configuration;
import ru.medvedev.lab1.domain.model.order.state.custom.CreatedCustomState;
import ru.medvedev.lab1.domain.model.order.state.custom.CustomOrderState;
import ru.medvedev.lab1.domain.model.users.Client;
import ru.medvedev.lab1.domain.model.users.ShowroomManager;
import ru.medvedev.lab1.domain.model.users.User;

@Getter
public class CustomOrder {
    private final String id;
    private final User user;
    private final ShowroomManager manager;
    private final Configuration configuration;

    @Setter
    private CustomOrderState state;

    public CustomOrder(String id, User user, ShowroomManager manager, Configuration configuration) {
        this.id = id;
        this.user = user;
        this.manager = manager;
        this.configuration = configuration;
        this.state = new CreatedCustomState();
    }

    public void switchState(String newState) {
        switch (newState) {
            case "approveByWarehouse": {
                approveByWarehouse();
                break;
            }
            case "awaitPayment": {
                awaitPayment();
                break;
            }
            case "pay": {
                pay();
                break;
            }
            case "awaitDelivery": {
                awaitDelivery();
                break;
            }
            case "readyForPickup": {
                readyForPickup();
                break;
            }
            case "complete": {
                complete();
                break;
            }
            case "cancel": {
                cancel();
                break;
            }
            default: {
                throw new IllegalStateTransitionException(String.format("Неизвестный статус заказа: '%s' ", newState));
            }
        }
    }

    public void approveByWarehouse() {
        state.approveByWarehouse(this);
    }

    public void awaitPayment() {
        state.awaitPayment(this);
    }

    public void pay() {
        state.pay(this);
    }

    public void awaitDelivery() {
        state.awaitDelivery(this);
    }

    public void readyForPickup() {
        state.readyForPickup(this);
    }

    public void complete() {
        state.complete(this);
    }

    public void cancel() {
        state.cancel(this);
    }

}
