package ru.medvedev.lab1.application.contract.service;

import ru.medvedev.lab1.application.contract.dto.CarDto;
import ru.medvedev.lab1.application.contract.dto.ComponentDto;

public interface CreateService {
    void createCar(String callerId, CarDto carDto);

    void createComponent(String callerId, ComponentDto componentDto);
}
