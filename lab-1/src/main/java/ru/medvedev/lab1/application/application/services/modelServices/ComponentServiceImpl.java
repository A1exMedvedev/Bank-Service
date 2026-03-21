package ru.medvedev.lab1.application.application.services.modelServices;

import ru.medvedev.lab1.application.abstraction.ApplicationContext;
import ru.medvedev.lab1.application.application.mapper.ComponentMapper;
import ru.medvedev.lab1.application.application.mapper.EnumMapper;
import ru.medvedev.lab1.application.application.services.BaseService;
import ru.medvedev.lab1.application.contract.dto.ComponentDto;
import ru.medvedev.lab1.application.contract.service.modelServices.ComponentService;
import ru.medvedev.lab1.domain.exeptions.EntityNotFoundException;
import ru.medvedev.lab1.domain.model.catalog.Component;
import ru.medvedev.lab1.domain.model.enums.ComponentType;
import ru.medvedev.lab1.domain.model.users.SystemAdministrator;
import ru.medvedev.lab1.domain.model.users.WarehouseAdministrator;

import java.util.List;

public class ComponentServiceImpl extends BaseService implements ComponentService {
    public ComponentServiceImpl(ApplicationContext context) {
        super(context);
    }

    @Override
    public List<ComponentDto> browseComponents(String callerId) {
        requireAnyRole(callerId, WarehouseAdministrator.class, SystemAdministrator.class);

        return context.components().findAll().stream().map(ComponentMapper::toDto).toList();
    }

    @Override
    public ComponentDto getComponent(String callerId, String componentId) {
        requireAnyRole(callerId, WarehouseAdministrator.class, SystemAdministrator.class);

        Component component =
                context.components().findById(componentId).orElseThrow(() -> new EntityNotFoundException("Узел не " + "найден"));
        return ComponentMapper.toDto(component);
    }

    @Override
    public void createComponent(String callerId, ComponentDto dto) {
        requireAnyRole(callerId, WarehouseAdministrator.class, SystemAdministrator.class);

        Component component = new Component(dto.id(), EnumMapper.parse(ComponentType.class, dto.type()), dto.name(),
                dto.priceModifier(), dto.compatibleCarModels());
        context.components().save(component);
    }
}
