package ru.medvedev.lab1.application.application.services.modelServices;

import ru.medvedev.lab1.application.abstraction.ApplicationContext;
import ru.medvedev.lab1.application.application.mapper.CarMapper;
import ru.medvedev.lab1.application.application.mapper.EnumMapper;
import ru.medvedev.lab1.application.application.services.BaseService;
import ru.medvedev.lab1.application.contract.dto.CarDto;
import ru.medvedev.lab1.application.contract.request.CarFilterRequest;
import ru.medvedev.lab1.application.contract.service.modelServices.CarService;
import ru.medvedev.lab1.domain.exeptions.EntityNotFoundException;
import ru.medvedev.lab1.domain.model.enums.BodyType;
import ru.medvedev.lab1.domain.model.enums.DriveType;
import ru.medvedev.lab1.domain.model.enums.FuelType;
import ru.medvedev.lab1.domain.model.enums.TransmissionType;
import ru.medvedev.lab1.domain.model.users.Client;
import ru.medvedev.lab1.domain.model.users.ShowroomManager;
import ru.medvedev.lab1.domain.model.users.SystemAdministrator;
import ru.medvedev.lab1.domain.model.users.WarehouseAdministrator;
import ru.medvedev.lab1.domain.model.vehicle.Car;

import java.util.List;

public class CarServiceImpl extends BaseService implements CarService {
    public CarServiceImpl(ApplicationContext context) {
        super(context);
    }

    @Override
    public List<CarDto> browseCars(String callerId, CarFilterRequest filter) {
        requireAnyRole(callerId, Client.class, ShowroomManager.class, WarehouseAdministrator.class,
                SystemAdministrator.class);

        BodyType bodyType = EnumMapper.parse(BodyType.class, filter.bodyType());
        FuelType fuelType = EnumMapper.parse(FuelType.class, filter.fuelType());
        TransmissionType transmission = EnumMapper.parse(TransmissionType.class, filter.transmission());
        DriveType driveType = EnumMapper.parse(DriveType.class, filter.driveType());

        return context.cars().findAll().stream().filter(c -> filter.price() == null || c.getPrice().compareTo(filter.price()) == 0).filter(c -> filter.brand() == null || c.getBrand().equalsIgnoreCase(filter.brand())).filter(c -> filter.brand() == null || filter.model() == null || c.getModel().equalsIgnoreCase(filter.model())).filter(c -> bodyType == null || c.getBodyType() == bodyType).filter(c -> fuelType == null || c.getFuelType() == fuelType).filter(c -> filter.minPowerHp() == null || c.getEnginePowerHp() >= filter.minPowerHp()).filter(c -> transmission == null || c.getTransmission() == transmission).filter(c -> driveType == null || c.getDriveType() == driveType).filter(c -> filter.color() == null || c.getColor().equalsIgnoreCase(filter.color())).map(CarMapper::toDto).toList();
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
    public CarDto getCar(String callerId, String carId) {
        requireAnyRole(callerId, Client.class, ShowroomManager.class, WarehouseAdministrator.class,
                SystemAdministrator.class);

        Car car = context.cars().findById(carId).orElseThrow(() -> new EntityNotFoundException("Авто не найдено"));
        return CarMapper.toDto(car);
    }
}
