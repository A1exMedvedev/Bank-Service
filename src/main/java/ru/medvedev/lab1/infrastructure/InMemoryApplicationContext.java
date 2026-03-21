package ru.medvedev.lab1.infrastructure;

import ru.medvedev.lab1.application.abstraction.ApplicationContext;
import ru.medvedev.lab1.application.abstraction.repository.*;
import ru.medvedev.lab1.infrastructure.repository.*;

public class InMemoryApplicationContext implements ApplicationContext {
    private final CarRepository carRepository;
    private final CarModelRepository carModelRepository;
    private final ComponentRepository componentRepository;
    private final InStockOrderRepository inStockOrderRepository;
    private final CustomOrderRepository customOrderRepository;
    private final TestDriveRepository testDriveRepository;
    private final UserRepository userRepository;

    public InMemoryApplicationContext() {
        this.carRepository = new InMemoryCarRepository();
        this.carModelRepository = new InMemoryCarModelRepository();
        this.componentRepository = new InMemoryComponentRepository();
        this.inStockOrderRepository = new InMemoryInStockOrderRepository();
        this.customOrderRepository = new InMemoryCustomOrderRepository();
        this.testDriveRepository = new InMemoryTestDriveRepository();
        this.userRepository = new InMemoryUserRepository();
    }

    @Override
    public CarRepository cars() {
        return carRepository;
    }

    @Override
    public CarModelRepository carModels() {
        return carModelRepository;
    }

    @Override
    public ComponentRepository components() {
        return componentRepository;
    }

    @Override
    public InStockOrderRepository inStockOrders() {
        return inStockOrderRepository;
    }

    @Override
    public CustomOrderRepository customOrders() {
        return customOrderRepository;
    }

    @Override
    public TestDriveRepository testDrives() {
        return testDriveRepository;
    }

    @Override
    public UserRepository users() {
        return userRepository;
    }
}
