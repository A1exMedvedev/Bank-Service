package ru.medvedev.lab1.application.contract.service.modelServices;

import ru.medvedev.lab1.application.contract.dto.ComponentDto;

import java.util.List;

public interface ComponentService {
    List<ComponentDto> browseComponents(String callerId);

    ComponentDto getComponent(String callerId, String componentId);

    void createComponent(String callerId, ComponentDto componentDto);
}
