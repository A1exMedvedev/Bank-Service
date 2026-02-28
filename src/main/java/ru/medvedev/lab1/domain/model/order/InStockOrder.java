package ru.medvedev.lab1.domain.model.order;

import lombok.Getter;
import lombok.Setter;
import ru.medvedev.lab1.domain.exeptions.IllegalStateTransitionException;
import ru.medvedev.lab1.domain.model.order.state.instock.CreatedInStockState;
import ru.medvedev.lab1.domain.model.order.state.instock.InStockOrderState;
import ru.medvedev.lab1.domain.model.users.Client;
import ru.medvedev.lab1.domain.model.users.ShowroomManager;
import ru.medvedev.lab1.domain.model.users.User;
import ru.medvedev.lab1.domain.model.vehicle.Car;

@Getter
public class InStockOrder {
    private final String id;
    private final User user;
    private final ShowroomManager manager;
    private final Car car;

    @Setter
    private InStockOrderState state;

    public InStockOrder(String id, User user, ShowroomManager manager, Car car) {
        this.id = id;
        this.user = user;
        this.manager = manager;
        this.car = car;
        this.state = new CreatedInStockState();
    }

    public void switchState(String newState) {
        switch (newState) {
            case "approveByManager": {
                approveByManager();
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

    public void approveByManager() {
        state.approveByManager(this);
    }

    public void awaitPayment() {
        state.awaitPayment(this);
    }

    public void pay() {
        state.pay(this);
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
