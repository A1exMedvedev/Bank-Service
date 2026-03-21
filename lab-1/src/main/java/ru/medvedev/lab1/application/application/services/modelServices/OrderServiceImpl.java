package ru.medvedev.lab1.application.application.services.modelServices;

import ru.medvedev.lab1.application.abstraction.ApplicationContext;
import ru.medvedev.lab1.application.application.mapper.EnumMapper;
import ru.medvedev.lab1.application.application.mapper.OrderMapper;
import ru.medvedev.lab1.application.application.services.BaseService;
import ru.medvedev.lab1.application.contract.dto.OrderDto;
import ru.medvedev.lab1.application.contract.request.CustomOrderRequest;
import ru.medvedev.lab1.application.contract.service.modelServices.OrderService;
import ru.medvedev.lab1.domain.exeptions.EntityNotFoundException;
import ru.medvedev.lab1.domain.model.catalog.CarModel;
import ru.medvedev.lab1.domain.model.catalog.Component;
import ru.medvedev.lab1.domain.model.catalog.Configuration;
import ru.medvedev.lab1.domain.model.enums.ComponentType;
import ru.medvedev.lab1.domain.model.order.CustomOrder;
import ru.medvedev.lab1.domain.model.order.InStockOrder;
import ru.medvedev.lab1.domain.model.users.Client;
import ru.medvedev.lab1.domain.model.users.ShowroomManager;
import ru.medvedev.lab1.domain.model.users.SystemAdministrator;
import ru.medvedev.lab1.domain.model.users.User;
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
        User user = requireAnyRole(callerId, Client.class, SystemAdministrator.class);
        Car car = context.cars().findById(carId).orElseThrow();
        ShowroomManager manager = findRandomManager();

        InStockOrder order = new InStockOrder(UUID.randomUUID().toString(), user, manager, car);
        context.inStockOrders().save(order);
        return order.getId();
    }

    @Override
    public String createCustomOrder(String callerId, CustomOrderRequest request) {
        User user = requireAnyRole(callerId, Client.class, SystemAdministrator.class);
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
        CustomOrder order = new CustomOrder(UUID.randomUUID().toString(), user, manager, config);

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
    public void switchInStockState(String callerId, String orderId, String newState) {
        requireAnyRole(callerId, ShowroomManager.class);
        InStockOrder order = getInStock(orderId);
        order.switchState(newState);
        context.inStockOrders().save(order);
    }

    @Override
    public void switchCustomState(String callerId, String orderId, String newState) {
        requireAnyRole(callerId, ShowroomManager.class);
        CustomOrder order = getCustom(orderId);
        order.switchState(newState);
        context.customOrders().save(order);
    }

    @Override
    public void deleteOrder(String callerId, String orderId) {
        requireAnyRole(callerId, SystemAdministrator.class);

        boolean deletedInStock = false;
        if (context.inStockOrders().findById(orderId).isPresent()) {
            context.inStockOrders().deleteById(orderId);
            deletedInStock = true;
        }

        boolean deletedCustom = false;
        if (context.customOrders().findById(orderId).isPresent()) {
            context.customOrders().deleteById(orderId);
            deletedCustom = true;
        }

        if (!deletedInStock && !deletedCustom) {
            throw new EntityNotFoundException("Заказ не найден ни в одном реестре: " + orderId);
        }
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
