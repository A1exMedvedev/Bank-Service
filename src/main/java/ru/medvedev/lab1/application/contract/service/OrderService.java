package ru.medvedev.lab1.application.contract.service;

import ru.medvedev.lab1.application.contract.dto.OrderDto;
import ru.medvedev.lab1.application.contract.request.CustomOrderRequest;

import java.util.List;

public interface OrderService {
    String createInStockOrder(String callerId, String carId);

    String createCustomOrder(String callerId, CustomOrderRequest request);

    List<OrderDto> viewInStockOrders(String callerId);

    List<OrderDto> viewCustomOrders(String callerId);

    void approveInStockOrder(String callerId, String orderId);

    void markInStockOrderPaid(String callerId, String orderId);

    void readyInStockOrder(String callerId, String orderId);

    void completeInStockOrder(String callerId, String orderId);

    void cancelInStockOrder(String callerId, String orderId);

    void approveCustomOrderByWarehouse(String callerId, String orderId);

    void markCustomOrderPaid(String callerId, String orderId);

    void markCustomOrderDelivered(String callerId, String orderId);

    void readyCustomOrder(String callerId, String orderId);

    void completeCustomOrder(String callerId, String orderId);

    void cancelCustomOrder(String callerId, String orderId);
}
