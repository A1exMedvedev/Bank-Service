package org.example;

import ru.medvedev.lab1.application.abstraction.ApplicationContext;
import ru.medvedev.lab1.application.application.services.UserServiceImpl;
import ru.medvedev.lab1.application.application.services.modelServices.CarServiceImpl;
import ru.medvedev.lab1.application.application.services.modelServices.ComponentServiceImpl;
import ru.medvedev.lab1.application.application.services.modelServices.OrderServiceImpl;
import ru.medvedev.lab1.application.application.services.modelServices.TestDriveServiceImpl;
import ru.medvedev.lab1.application.contract.dto.CarDto;
import ru.medvedev.lab1.application.contract.dto.ComponentDto;
import ru.medvedev.lab1.application.contract.dto.OrderDto;
import ru.medvedev.lab1.application.contract.dto.UserDto;
import ru.medvedev.lab1.application.contract.request.CarFilterRequest;
import ru.medvedev.lab1.application.contract.request.CustomOrderRequest;
import ru.medvedev.lab1.application.contract.service.UserService;
import ru.medvedev.lab1.application.contract.service.modelServices.CarService;
import ru.medvedev.lab1.application.contract.service.modelServices.ComponentService;
import ru.medvedev.lab1.application.contract.service.modelServices.OrderService;
import ru.medvedev.lab1.application.contract.service.modelServices.TestDriveService;
import ru.medvedev.lab1.domain.exeptions.AccessDeniedException;
import ru.medvedev.lab1.domain.model.catalog.CarModel;
import ru.medvedev.lab1.domain.model.enums.ComponentType;
import ru.medvedev.lab1.domain.model.users.SystemAdministrator;
import ru.medvedev.lab1.infrastructure.InMemoryApplicationContext;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class App {
    private static ApplicationContext context;

    private static UserService userService;
    private static CarService carService;
    private static ComponentService componentService;
    private static OrderService orderService;
    private static TestDriveService testDriveService;

    private static final String sysAdminId = "root-admin";
    private static final String warehouseAdminId = "w-admin-1";
    private static final String managerId = "manager-1";
    private static final String clientId = "client-1";

    private static String availableCarId;
    private static final String bmwModelId = "bmw-320i";

    public static void main(String[] args) {
        try {
            initSystem();

            SystemAdminBootstrap();

            WarehouseBootstrap();

            ClientBrowseTestDriveAndBuyInStock();

            CustomConfigurationOrder();

            SecurityAndRBAC();

            OrderCancellation();

            System.out.println("\n==============================================");
            System.out.println("ВСЕ СЦЕНАРИИ УСПЕШНО ПРОЙДЕНЫ!");
            System.out.println("==============================================");

        } catch (Throwable e) {
            System.err.println("\n==============================================");
            System.err.println("ПРОИЗОШЛА ОШИБКА ПРИ ВЫПОЛНЕНИИ:");
            e.printStackTrace();
            System.err.println("==============================================");
        }
    }

    private static void initSystem() {
        context = new InMemoryApplicationContext();

        userService = new UserServiceImpl(context);
        carService = new CarServiceImpl(context);
        componentService = new ComponentServiceImpl(context);
        orderService = new OrderServiceImpl(context);
        testDriveService = new TestDriveServiceImpl(context);

        SystemAdministrator root = new SystemAdministrator(sysAdminId, "Главный Архитектор");
        context.users().save(root);
    }

    private static void SystemAdminBootstrap() {
        printSection("Сисадмин настраивает пользователей (CRUD Users)");

        userService.createWarehouseAdmin(sysAdminId, new UserDto(warehouseAdminId, "Складской Олег"));
        userService.createShowroomManager(sysAdminId, new UserDto(managerId, "Менеджер Анна"));
        userService.createClient(sysAdminId, new UserDto(clientId, "Клиентов Иван"));

        System.out.println("Сисадмин успешно создал персонал и тестового клиента.");
    }

    private static void WarehouseBootstrap() {
        printSection("Склад завозит машины и запчасти (CRUD Склада)");

        CarDto newCar = new CarDto("1", "Lada", "Vesta", new BigDecimal("2000000"),
                "SEDAN", "PETROL", 106, 2.0, "MANUAL", "FWD", "White", true);
        carService.createCar(warehouseAdminId, newCar);

        availableCarId = context.cars().findAll().get(0).getId();
        System.out.println("На склад поступил автомобиль Lada Vesta (ID: " + availableCarId + ")");

        componentService.createComponent(warehouseAdminId, new ComponentDto("1", "WHEELS", "17'' Base", BigDecimal.ZERO, Set.of(bmwModelId)));
        componentService.createComponent(warehouseAdminId, new ComponentDto("2", "TRANSMISSION", "Auto 8AT", BigDecimal.ZERO, Set.of(bmwModelId)));
        componentService.createComponent(warehouseAdminId, new ComponentDto("3", "STEERING_WHEEL", "Sport Base", BigDecimal.ZERO, Set.of(bmwModelId)));
        componentService.createComponent(warehouseAdminId, new ComponentDto("4", "INTERIOR", "Fabric", BigDecimal.ZERO, Set.of(bmwModelId)));

        componentService.createComponent(warehouseAdminId, new ComponentDto("5", "WHEELS", "19'' M-Sport", new BigDecimal("95000"), Set.of(bmwModelId)));
        componentService.createComponent(warehouseAdminId, new ComponentDto("6", "INTERIOR", "Leather Dakota", new BigDecimal("110000"), Set.of(bmwModelId)));

        var parts = context.components().findAll();
        CarModel bmw = new CarModel(bmwModelId, "BMW", "320i", new BigDecimal("3500000"), Map.of(
                ComponentType.WHEELS, parts.get(0), ComponentType.TRANSMISSION, parts.get(1),
                ComponentType.STEERING_WHEEL, parts.get(2), ComponentType.INTERIOR, parts.get(3)
        ));
        context.carModels().save(bmw);

        System.out.println("Каталог запчастей и моделей для конфигуратора заполнен.");
    }

    private static void ClientBrowseTestDriveAndBuyInStock() {
        printSection("Тест-драйв и покупка авто в наличии");

        testDriveService.setTestDriveAvailability(managerId, availableCarId, true);
        System.out.println("Менеджер разрешил тест-драйв для Lada Vesta.");

        CarFilterRequest filter = new CarFilterRequest(new BigDecimal("2000000"), null, null, null, null, null, null, null, "White");
        List<CarDto> foundCars = carService.browseCars(clientId, filter);
        System.out.println("Клиент нашел машин по фильтру (Белая, = 2млн): " + foundCars.size());

        testDriveService.bookTestDrive(clientId, availableCarId, LocalDateTime.now().plusDays(2));
        System.out.println("Клиент успешно записался на тест-драйв.");

        String orderId = orderService.createInStockOrder(clientId, availableCarId);
        System.out.println("\nКлиент оформил заказ на машину в наличии (ID: " + orderId + ")");

        orderService.switchInStockState(managerId, orderId, "approveByManager");
        System.out.println("Менеджер перевел заказ в статус: Согласован менеджером");

        orderService.switchInStockState(managerId, orderId, "awaitPayment");
        orderService.switchInStockState(managerId, orderId, "pay");
        System.out.println("Менеджер перевел заказ в статус: Оплачен");

        orderService.switchInStockState(managerId, orderId, "readyForPickup");
        System.out.println("Менеджер перевел заказ в статус: Готов к выдаче");

        orderService.switchInStockState(managerId, orderId, "complete");
        System.out.println("Менеджер перевел заказ в статус: ЗАВЕРШЕН");
    }

    private static void CustomConfigurationOrder() {
        printSection("Конфигуратор автомобилей (Custom Order State Machine)");

        var parts = context.components().findAll();
        String sportWheelsId = parts.stream().filter(p -> p.name().contains("19''")).findFirst().get().id();
        String autoTransId = parts.stream().filter(p -> p.type() == ComponentType.TRANSMISSION).findFirst().get().id();
        String steerId = parts.stream().filter(p -> p.type() == ComponentType.STEERING_WHEEL).findFirst().get().id();
        String leatherInteriorId = parts.stream().filter(p -> p.name().contains("Dakota")).findFirst().get().id();

        CustomOrderRequest req = new CustomOrderRequest(bmwModelId, Map.of(
                "WHEELS", sportWheelsId,
                "TRANSMISSION", autoTransId,
                "STEERING_WHEEL", steerId,
                "INTERIOR", leatherInteriorId
        ));

        String orderId = orderService.createCustomOrder(clientId, req);
        System.out.println("Клиент собрал BMW 320i. Заказ создан (ID: " + orderId + ")");

        orderService.switchCustomState(managerId, orderId, "approveByWarehouse");
        System.out.println("Менеджер/Склад перевел заказ в статус: Согласован складом");

        orderService.switchCustomState(managerId, orderId, "awaitPayment");
        orderService.switchCustomState(managerId, orderId, "pay");
        System.out.println("Менеджер перевел заказ в статус: Оплачен");

        orderService.switchCustomState(managerId, orderId, "awaitDelivery");
        System.out.println("Склад перевел заказ в статус: Ожидает доставки автомобиля");

        orderService.switchCustomState(managerId, orderId, "readyForPickup");
        System.out.println("Менеджер перевел заказ в статус: Автомобиль готов к выдаче");

        orderService.switchCustomState(managerId, orderId, "complete");
        System.out.println("Менеджер перевел заказ в статус: ЗАВЕРШЕН");
    }

    private static void SecurityAndRBAC() {
        printSection("Проверка безопасности и прав доступа");

        carService.createCar(warehouseAdminId, new CarDto("test-car", "Kia", "Rio", BigDecimal.ZERO, "SEDAN", "PETROL", 100, 1.6, "MANUAL", "FWD", "White", true));
        String orderId = orderService.createInStockOrder(clientId, "test-car");

        try {
            System.out.print("Попытка Клиента переключить статус заказа... ");
            orderService.switchInStockState(clientId, orderId, "Согласован менеджером");
            System.err.println("ПРОВАЛ: Защита не сработала!");
        } catch (AccessDeniedException e) {
            System.out.println("БЛОКИРОВКА УСПЕШНА: " + e.getMessage());
        }

        try {
            System.out.print("Попытка Менеджера создать машину на складе... ");
            carService.createCar(managerId, new CarDto("2", "Audi", "A4", BigDecimal.ZERO, "SEDAN", "PETROL", 100, 2.0, "MANUAL", "FWD", "White", true));
            System.err.println("ПРОВАЛ: Защита не сработала!");
        } catch (AccessDeniedException e) {
            System.out.println("БЛОКИРОВКА УСПЕШНА: " + e.getMessage());
        }
    }

    private static void OrderCancellation() {
        printSection("Отмена заказа");

        String orderId = orderService.createInStockOrder(clientId, availableCarId);
        System.out.println("Оформлен новый заказ для отмены.");

        orderService.switchInStockState(managerId, orderId, "cancel");

        List<OrderDto> orders = orderService.viewInStockOrders(managerId);
        String finalStatus = orders.stream().filter(o -> o.id().equals(orderId)).findFirst().get().status();

        System.out.println("Менеджер отменил заказ. Текущий статус заказа: " + finalStatus);
    }

    private static void printSection(String text) {
        System.out.println("\n--- " + text + " ---");
    }
}