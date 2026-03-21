package ru.medvedev.tests.lab1;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.medvedev.lab1.application.abstraction.ApplicationContext;
import ru.medvedev.lab1.application.application.services.modelServices.OrderServiceImpl;
import ru.medvedev.lab1.domain.exeptions.AccessDeniedException;
import ru.medvedev.lab1.domain.exeptions.IllegalStateTransitionException;
import ru.medvedev.lab1.domain.model.enums.BodyType;
import ru.medvedev.lab1.domain.model.enums.DriveType;
import ru.medvedev.lab1.domain.model.enums.FuelType;
import ru.medvedev.lab1.domain.model.enums.TransmissionType;
import ru.medvedev.lab1.domain.model.order.InStockOrder;
import ru.medvedev.lab1.domain.model.users.Client;
import ru.medvedev.lab1.domain.model.users.ShowroomManager;
import ru.medvedev.lab1.domain.model.vehicle.Car;
import ru.medvedev.lab1.infrastructure.InMemoryApplicationContext;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

public class OrderServiceImplTest {

    private OrderServiceImpl orderService;
    private ApplicationContext context;

    private final String CLIENT_ID = "client-1";
    private final String MANAGER_ID = "manager-1";
    private final String CAR_ID = "car-1";

    @BeforeEach
    void setUp() {
        context = new InMemoryApplicationContext();
        orderService = new OrderServiceImpl(context);

        context.users().save(new Client(CLIENT_ID, "Клиент 1"));
        context.users().save(new ShowroomManager(MANAGER_ID, "Менеджер"));

        context.cars().save(new Car(CAR_ID, "Lada", "Vesta", BigDecimal.ZERO, BodyType.SEDAN, FuelType.PETROL, 100, 1.6, TransmissionType.MANUAL, DriveType.FWD, "White"));
    }

    @Test
    void createInStockOrder_ShouldSuccess_WhenClient() {
        String orderId = orderService.createInStockOrder(CLIENT_ID, CAR_ID);

        assertNotNull(orderId);
        assertTrue(context.inStockOrders().findById(orderId).isPresent());
    }

    @Test
    void createInStockOrder_ShouldThrowAccessDenied_WhenManager() {
        assertThrows(AccessDeniedException.class, () -> orderService.createInStockOrder(MANAGER_ID, CAR_ID));
    }

    @Test
    void switchInStockState_ShouldChangeStatusToApproved_WhenManager() {
        String orderId = orderService.createInStockOrder(CLIENT_ID, CAR_ID);

        orderService.switchInStockState(MANAGER_ID, orderId, "approveByManager");

        InStockOrder order = context.inStockOrders().findById(orderId).get();
        assertEquals("Согласован менеджером", order.getState().getName());
    }

    @Test
    void switchInStockState_ShouldThrowIllegalState_WhenPayingNotApprovedYet() {
        String orderId = orderService.createInStockOrder(CLIENT_ID, CAR_ID);

        assertThrows(IllegalStateTransitionException.class, () -> orderService.switchInStockState(MANAGER_ID, orderId, "pay"));
    }

    @Test
    void switchInStockState_Cancel_ShouldSuccess_WhenManager() {
        String orderId = orderService.createInStockOrder(CLIENT_ID, CAR_ID);

        orderService.switchInStockState(MANAGER_ID, orderId, "cancel");

        InStockOrder order = context.inStockOrders().findById(orderId).get();
        assertEquals("Отменен", order.getState().getName());
    }

    @Test
    void switchInStockState_ShouldThrowAccessDenied_WhenClientTriesToChangeState() {
        String orderId = orderService.createInStockOrder(CLIENT_ID, CAR_ID);

        assertThrows(AccessDeniedException.class, () -> orderService.switchInStockState(CLIENT_ID, orderId, "cancel"));
    }

    @Test
    void switchInStockState_ShouldThrowIllegalState_WhenCancellingAlreadyCompletedOrder() {
        String orderId = orderService.createInStockOrder(CLIENT_ID, CAR_ID);

        orderService.switchInStockState(MANAGER_ID, orderId, "approveByManager");
        orderService.switchInStockState(MANAGER_ID, orderId, "awaitPayment");
        orderService.switchInStockState(MANAGER_ID, orderId, "pay");
        orderService.switchInStockState(MANAGER_ID, orderId, "readyForPickup");
        orderService.switchInStockState(MANAGER_ID, orderId, "complete");

        assertThrows(IllegalStateTransitionException.class, () -> orderService.switchInStockState(MANAGER_ID, orderId, "cancel"));
    }
}