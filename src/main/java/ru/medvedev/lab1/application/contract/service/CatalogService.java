package ru.medvedev.lab1.application.contract.service;

import ru.medvedev.lab1.application.contract.dto.CarDto;
import ru.medvedev.lab1.application.contract.dto.ComponentDto;
import ru.medvedev.lab1.application.contract.request.CarFilterRequest;

import java.util.List;

public interface CatalogService {
    List<CarDto> browseCars(String callerId, CarFilterRequest filter);

    CarDto getCar(String callerId, String carId);

    List<ComponentDto> browseComponents(String callerId);

    ComponentDto getComponent(String callerId, String componentId);
}
