package ru.medvedev.lab1.application.contract.service.modelServices;

import ru.medvedev.lab1.application.contract.dto.OrderDto;
import ru.medvedev.lab1.application.contract.request.CustomOrderRequest;

import java.util.List;

public interface OrderService {
    String createInStockOrder(String callerId, String carId);

    String createCustomOrder(String callerId, CustomOrderRequest request);

    List<OrderDto> viewInStockOrders(String callerId);

    List<OrderDto> viewCustomOrders(String callerId);

    void switchInStockState(String callerId, String orderId, String newState);

    void switchCustomState(String callerId, String orderId, String newState);

    void deleteOrder(String callerId, String orderId);
}
