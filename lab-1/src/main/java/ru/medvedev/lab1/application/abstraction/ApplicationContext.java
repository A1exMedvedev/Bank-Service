package ru.medvedev.lab1.application.abstraction;

import ru.medvedev.lab1.application.abstraction.repository.*;

public interface ApplicationContext {
    CarRepository cars();

    CarModelRepository carModels();

    ComponentRepository components();

    InStockOrderRepository inStockOrders();

    CustomOrderRepository customOrders();

    TestDriveRepository testDrives();

    UserRepository users();
}