package ru.medvedev.lab1.application.contract.service.modelServices;

import ru.medvedev.lab1.application.contract.dto.CarDto;
import ru.medvedev.lab1.application.contract.request.CarFilterRequest;

import java.util.List;

public interface CarService {
    List<CarDto> browseCars(String callerId, CarFilterRequest filter);

    void createCar(String callerId, CarDto carDto);

    CarDto getCar(String callerId, String carId);
}
