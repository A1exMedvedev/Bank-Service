package ru.medvedev.lab1.domain.model.order;

import lombok.Getter;
import ru.medvedev.lab1.domain.exeptions.DomainValidationException;
import ru.medvedev.lab1.domain.model.users.Client;
import ru.medvedev.lab1.domain.model.users.User;
import ru.medvedev.lab1.domain.model.vehicle.Car;

import java.time.LocalDateTime;

@Getter
public class TestDriveRequest {
    private final String id;
    private final User user;
    private final Car car;
    private final LocalDateTime startTime;

    public TestDriveRequest(String id, User user, Car car, LocalDateTime startTime) {
        if (!car.isAvailableForTestDrive()) {
            throw new DomainValidationException("Этот автомобиль недоступен для тест-драйва");
        }
        if (startTime.isBefore(LocalDateTime.now())) {
            throw new DomainValidationException("Время тест-драйва не может быть в прошлом");
        }
        this.id = id;
        this.user = user;
        this.car = car;
        this.startTime = startTime;
    }
}
