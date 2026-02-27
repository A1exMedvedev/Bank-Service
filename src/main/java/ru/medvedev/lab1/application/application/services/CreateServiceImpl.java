package ru.medvedev.lab1.application.application.services;

import ru.medvedev.lab1.application.abstraction.ApplicationContext;
import ru.medvedev.lab1.application.application.mapper.EnumMapper;
import ru.medvedev.lab1.application.contract.dto.CarDto;
import ru.medvedev.lab1.application.contract.dto.ComponentDto;
import ru.medvedev.lab1.application.contract.service.CreateService;
import ru.medvedev.lab1.domain.model.catalog.Component;
import ru.medvedev.lab1.domain.model.enums.*;
import ru.medvedev.lab1.domain.model.users.SystemAdministrator;
import ru.medvedev.lab1.domain.model.users.WarehouseAdministrator;
import ru.medvedev.lab1.domain.model.vehicle.Car;

public class CreateServiceImpl extends BaseService implements CreateService {

    public CreateServiceImpl(ApplicationContext context) {
        super(context);
    }

    @Override
    public void createCar(String callerId, CarDto dto) {
        requireAnyRole(callerId, WarehouseAdministrator.class, SystemAdministrator.class);

        Car car = new Car(dto.id(), dto.brand(), dto.model(), dto.price(), EnumMapper.parse(BodyType.class,
                dto.bodyType()), EnumMapper.parse(FuelType.class, dto.fuelType()), dto.powerHp(),
                dto.engineVolumeLiters(), EnumMapper.parse(TransmissionType.class, dto.transmission()),
                EnumMapper.parse(DriveType.class, dto.driveType()), dto.color());
        context.cars().save(car);
    }

    @Override
    public void createComponent(String callerId, ComponentDto dto) {
        requireAnyRole(callerId, WarehouseAdministrator.class, SystemAdministrator.class);

        Component component = new Component(dto.id(), EnumMapper.parse(ComponentType.class, dto.type()), dto.name(),
                dto.priceModifier(), dto.compatibleCarModels());
        context.components().save(component);
    }
}
