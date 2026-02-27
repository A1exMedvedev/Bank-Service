package ru.medvedev.lab1.application.application.services;

import ru.medvedev.lab1.application.abstraction.ApplicationContext;
import ru.medvedev.lab1.application.application.mapper.EnumMapper;
import ru.medvedev.lab1.application.contract.dto.CarDto;
import ru.medvedev.lab1.application.contract.dto.ComponentDto;
import ru.medvedev.lab1.application.contract.dto.UserDto;
import ru.medvedev.lab1.application.contract.service.SystemAdminCRUDService;
import ru.medvedev.lab1.domain.exeptions.EntityNotFoundException;
import ru.medvedev.lab1.domain.model.catalog.Component;
import ru.medvedev.lab1.domain.model.enums.*;
import ru.medvedev.lab1.domain.model.users.*;
import ru.medvedev.lab1.domain.model.vehicle.Car;

import java.util.UUID;

public class SystemAdminCRUDServiceImpl extends BaseService implements SystemAdminCRUDService {
    public SystemAdminCRUDServiceImpl(ApplicationContext context) {
        super(context);
    }

    @Override
    public String createCar(String callerId, CarDto dto) {
        requireAnyRole(callerId, SystemAdministrator.class);

        Car car = new Car(dto.id(), dto.brand(), dto.model(), dto.price(), EnumMapper.parse(BodyType.class,
                dto.bodyType()), EnumMapper.parse(FuelType.class, dto.fuelType()), dto.powerHp(),
                dto.engineVolumeLiters(), EnumMapper.parse(TransmissionType.class, dto.transmission()),
                EnumMapper.parse(DriveType.class, dto.driveType()), dto.color());
        context.cars().save(car);
        return car.getId();
    }

    @Override
    public void updateCar(String callerId, String carId, CarDto dto) {
        requireAnyRole(callerId, SystemAdministrator.class);
        if (context.cars().findById(carId).isEmpty()) {
            throw new EntityNotFoundException("Машина не найдена: " + carId);
        }

        Car car = new Car(carId, dto.brand(), dto.model(), dto.price(), EnumMapper.parse(BodyType.class,
                dto.bodyType()), EnumMapper.parse(FuelType.class, dto.fuelType()), dto.powerHp(),
                dto.engineVolumeLiters(), EnumMapper.parse(TransmissionType.class, dto.transmission()),
                EnumMapper.parse(DriveType.class, dto.driveType()), dto.color());
        context.cars().save(car);
    }

    @Override
    public void deleteCar(String callerId, String carId) {
        requireAnyRole(callerId, SystemAdministrator.class);
        context.cars().deleteById(carId);
    }

    @Override
    public String createComponent(String callerId, ComponentDto dto) {
        requireAnyRole(callerId, SystemAdministrator.class);

        Component component = new Component(dto.id(), EnumMapper.parse(ComponentType.class, dto.type()), dto.name(), dto.priceModifier(),
                dto.compatibleCarModels());
        context.components().save(component);
        return component.id();
    }

    @Override
    public void updateComponent(String callerId, String componentId, ComponentDto dto) {
        requireAnyRole(callerId, SystemAdministrator.class);
        if (context.components().findById(componentId).isEmpty()) {
            throw new EntityNotFoundException("Запчасть не найдена: " + componentId);
        }

        Component component = new Component(componentId, EnumMapper.parse(ComponentType.class, dto.type()), dto.name(), dto.priceModifier(),
                dto.compatibleCarModels());
        context.components().save(component);
    }

    @Override
    public void deleteComponent(String callerId, String componentId) {
        requireAnyRole(callerId, SystemAdministrator.class);
        context.components().deleteById(componentId);
    }

    @Override
    public String createSystemAdmin(String callerId, UserDto dto) {
        requireAnyRole(callerId, SystemAdministrator.class);

        SystemAdministrator user = new SystemAdministrator(dto.id(), dto.fullName());
        context.users().save(user);
        return user.id();
    }

    @Override
    public void updateSystemAdmin(String callerId, String userId, UserDto dto) {
        requireAnyRole(callerId, SystemAdministrator.class);

        if (context.users().findById(userId).isEmpty()) {
            throw new EntityNotFoundException("Пользователь не найден: " + userId);
        }

        SystemAdministrator user = new SystemAdministrator(userId, dto.fullName());
        context.users().save(user);
    }

    @Override
    public String createWarehouseAdmin(String callerId, UserDto dto) {
        requireAnyRole(callerId, SystemAdministrator.class);

        WarehouseAdministrator user = new WarehouseAdministrator(dto.id(), dto.fullName());
        context.users().save(user);
        return user.id();
    }

    @Override
    public void updateWarehouseAdmin(String callerId, String userId, UserDto dto) {
        requireAnyRole(callerId, SystemAdministrator.class);

        if (context.users().findById(userId).isEmpty()) {
            throw new EntityNotFoundException("Пользователь не найден: " + userId);
        }

        WarehouseAdministrator user = new WarehouseAdministrator(userId, dto.fullName());
        context.users().save(user);
    }

    @Override
    public String createClient(String callerId, UserDto dto) {
        requireAnyRole(callerId, SystemAdministrator.class);

        Client user = new Client(dto.id(), dto.fullName());
        context.users().save(user);
        return user.id();
    }

    @Override
    public void updateClient(String callerId, String userId, UserDto dto) {
        requireAnyRole(callerId, SystemAdministrator.class);

        if (context.users().findById(userId).isEmpty()) {
            throw new EntityNotFoundException("Пользователь не найден: " + userId);
        }

        Client user = new Client(userId, dto.fullName());
        context.users().save(user);
    }

    @Override
    public String createShowroomManager(String callerId, UserDto dto) {
        requireAnyRole(callerId, SystemAdministrator.class);

        ShowroomManager user = new ShowroomManager(dto.id(), dto.fullName());
        context.users().save(user);
        return user.id();
    }

    @Override
    public void updateShowroomManager(String callerId, String userId, UserDto dto) {
        requireAnyRole(callerId, SystemAdministrator.class);

        if (context.users().findById(userId).isEmpty()) {
            throw new EntityNotFoundException("Пользователь не найден: " + userId);
        }

        ShowroomManager user = new ShowroomManager(userId, dto.fullName());
        context.users().save(user);
    }

    @Override
    public void deleteUser(String callerId, String userId) {
        requireAnyRole(callerId, SystemAdministrator.class);

        if (callerId.equals(userId)) {
            throw new IllegalArgumentException("Администратор не может удалить сам себя!");
        }
        context.users().deleteById(userId);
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
}
