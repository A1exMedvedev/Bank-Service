package ru.medvedev.lab1.application.application.services;

import ru.medvedev.lab1.application.abstraction.ApplicationContext;
import ru.medvedev.lab1.application.application.mapper.EnumMapper;
import ru.medvedev.lab1.application.application.mapper.OrderMapper;
import ru.medvedev.lab1.application.contract.dto.OrderDto;
import ru.medvedev.lab1.application.contract.request.CustomOrderRequest;
import ru.medvedev.lab1.application.contract.service.OrderService;
import ru.medvedev.lab1.domain.exeptions.AccessDeniedException;
import ru.medvedev.lab1.domain.exeptions.EntityNotFoundException;
import ru.medvedev.lab1.domain.model.catalog.CarModel;
import ru.medvedev.lab1.domain.model.catalog.Component;
import ru.medvedev.lab1.domain.model.catalog.Configuration;
import ru.medvedev.lab1.domain.model.enums.ComponentType;
import ru.medvedev.lab1.domain.model.order.CustomOrder;
import ru.medvedev.lab1.domain.model.order.InStockOrder;
import ru.medvedev.lab1.domain.model.users.Client;
import ru.medvedev.lab1.domain.model.users.ShowroomManager;
import ru.medvedev.lab1.domain.model.users.User;
import ru.medvedev.lab1.domain.model.users.WarehouseAdministrator;
import ru.medvedev.lab1.domain.model.vehicle.Car;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

public class OrderServiceImpl extends BaseService implements OrderService {

    public OrderServiceImpl(ApplicationContext context) {
        super(context);
    }

    @Override
    public String createInStockOrder(String callerId, String carId) {
        Client client = (Client) requireAnyRole(callerId, Client.class);
        Car car = context.cars().findById(carId).orElseThrow();
        ShowroomManager manager = findRandomManager();

        InStockOrder order = new InStockOrder(UUID.randomUUID().toString(), client, manager, car);
        context.inStockOrders().save(order);
        return order.getId();
    }

    @Override
    public String createCustomOrder(String callerId, CustomOrderRequest request) {
        Client client = (Client) requireAnyRole(callerId, Client.class);
        ShowroomManager manager = findRandomManager();
        CarModel model = context.carModels().findById(request.carModelId()).orElseThrow();

        Map<ComponentType, Component> components =
                request.selectedComponentIds()
                        .entrySet()
                        .stream()
                        .collect(Collectors.toMap(e -> EnumMapper.parse(ComponentType.class, e.getKey()), e -> context.components()
                                .findById(e.getValue())
                                .orElseThrow()));

        Configuration config = new Configuration(model, components);
        CustomOrder order = new CustomOrder(UUID.randomUUID().toString(), client, manager, config);

        context.customOrders().save(order);
        return order.getId();
    }

    @Override
    public List<OrderDto> viewInStockOrders(String callerId) {
        requireAnyRole(callerId, ShowroomManager.class);
        return context.inStockOrders().findAll().stream().map(OrderMapper::toDto).toList();
    }

    @Override
    public List<OrderDto> viewCustomOrders(String callerId) {
        requireAnyRole(callerId, ShowroomManager.class);
        return context.customOrders().findAll().stream().map(OrderMapper::toDto).toList();
    }

    @Override
    public void approveInStockOrder(String callerId, String orderId) {
        requireAnyRole(callerId, ShowroomManager.class);
        InStockOrder order = getInStock(orderId);
        order.approveByManager();
        context.inStockOrders().save(order);
    }

    @Override
    public void markInStockOrderPaid(String callerId, String orderId) {
        requireAnyRole(callerId, ShowroomManager.class);
        InStockOrder order = getInStock(orderId);
        order.awaitPayment();
        order.pay();
        context.inStockOrders().save(order);
    }

    @Override
    public void readyInStockOrder(String callerId, String orderId) {
        requireAnyRole(callerId, ShowroomManager.class);
        InStockOrder order = getInStock(orderId);
        order.readyForPickup();
        context.inStockOrders().save(order);
    }

    @Override
    public void completeInStockOrder(String callerId, String orderId) {
        requireAnyRole(callerId, ShowroomManager.class);
        InStockOrder order = getInStock(orderId);
        order.complete();
        context.inStockOrders().save(order);
    }

    @Override
    public void cancelInStockOrder(String callerId, String orderId) {
        User user = requireAnyRole(callerId, Client.class, ShowroomManager.class);
        InStockOrder order = getInStock(orderId);
        if (user instanceof Client && !order.getClient().id().equals(user.id())) {
            throw new AccessDeniedException("Чужой заказ");
        }
        order.cancel();
        context.inStockOrders().save(order);
    }

    @Override
    public void approveCustomOrderByWarehouse(String callerId, String orderId) {
        requireAnyRole(callerId, WarehouseAdministrator.class);
        CustomOrder order = getCustom(orderId);
        order.approveByWarehouse();
        context.customOrders().save(order);
    }

    @Override
    public void markCustomOrderPaid(String callerId, String orderId) {
        requireAnyRole(callerId, ShowroomManager.class);
        CustomOrder order = getCustom(orderId);
        order.awaitPayment();
        order.pay();
        context.customOrders().save(order);
    }

    @Override
    public void markCustomOrderDelivered(String callerId, String orderId) {
        requireAnyRole(callerId, WarehouseAdministrator.class, ShowroomManager.class);
        CustomOrder order = getCustom(orderId);
        order.awaitDelivery();
        context.customOrders().save(order);
    }

    @Override
    public void readyCustomOrder(String callerId, String orderId) {
        requireAnyRole(callerId, ShowroomManager.class);

        CustomOrder order = getCustom(orderId);
        order.readyForPickup();

        context.customOrders().save(order);
    }

    @Override
    public void completeCustomOrder(String callerId, String orderId) {
        requireAnyRole(callerId, ShowroomManager.class);

        CustomOrder order = getCustom(orderId);
        order.complete();

        context.customOrders().save(order);
    }

    @Override
    public void cancelCustomOrder(String callerId, String orderId) {
        User user = requireAnyRole(callerId, Client.class, ShowroomManager.class);
        CustomOrder order = getCustom(orderId);

        if (user instanceof Client && !order.getClient().id().equals(user.id())) {
            throw new AccessDeniedException("Вы не можете отменить чужой заказ");
        }

        order.cancel();

        context.customOrders().save(order);
    }

    private CustomOrder getCustom(String id) {
        return context.customOrders().findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Заказ с конфигурацией не найден: " + id));
    }

    private InStockOrder getInStock(String id) {
        return context.inStockOrders().findById(id).orElseThrow();
    }

    private ShowroomManager findRandomManager() {
        return context.users().findAll().stream().filter(u -> u instanceof ShowroomManager).map(u -> (ShowroomManager) u).findAny().orElseThrow();
    }
}
