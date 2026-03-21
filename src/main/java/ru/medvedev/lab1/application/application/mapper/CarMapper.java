package ru.medvedev.lab1.application.application.mapper;

import ru.medvedev.lab1.application.contract.dto.CarDto;
import ru.medvedev.lab1.domain.model.vehicle.Car;

public final class CarMapper {
    private CarMapper() {
    }

    public static CarDto toDto(Car car) {
        return new CarDto(
                car.getId(),
                car.getBrand(),
                car.getModel(),
                car.getPrice(),
                car.getBodyType().name(),
                car.getFuelType().name(),
                car.getEnginePowerHp(),
                car.getEngineVolumeLiters(),
                car.getTransmission().name(),
                car.getDriveType().name(),
                car.getColor(),
                car.isAvailableForTestDrive()
        );
    }
}
