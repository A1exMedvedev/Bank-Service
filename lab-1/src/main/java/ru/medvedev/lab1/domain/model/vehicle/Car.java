package ru.medvedev.lab1.domain.model.vehicle;

import lombok.Getter;
import lombok.Setter;
import ru.medvedev.lab1.domain.model.enums.BodyType;
import ru.medvedev.lab1.domain.model.enums.DriveType;
import ru.medvedev.lab1.domain.model.enums.FuelType;
import ru.medvedev.lab1.domain.model.enums.TransmissionType;

import java.math.BigDecimal;

@Getter
public class Car {
    private final String id;
    private final String brand;
    private final String model;
    private final BigDecimal price;
    private final BodyType bodyType;
    private final FuelType fuelType;
    private final Integer enginePowerHp;
    private final Double engineVolumeLiters;
    private final TransmissionType transmission;
    private final DriveType driveType;
    private final String color;
    @Setter
    private boolean isAvailableForTestDrive;

    public Car(String id, String brand, String model, BigDecimal price, BodyType bodyType,
               FuelType fuelType, Integer enginePowerHp, Double engineVolumeLiters,
               TransmissionType transmission, DriveType driveType, String color) {
        this.id = id;
        this.brand = brand;
        this.model = model;
        this.price = price;
        this.bodyType = bodyType;
        this.fuelType = fuelType;
        this.enginePowerHp = enginePowerHp;
        this.engineVolumeLiters = engineVolumeLiters;
        this.transmission = transmission;
        this.driveType = driveType;
        this.color = color;
        this.isAvailableForTestDrive = false;
    }
}
