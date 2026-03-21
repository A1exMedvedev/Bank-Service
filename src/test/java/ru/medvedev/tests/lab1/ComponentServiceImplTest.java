package ru.medvedev.tests.lab1;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.medvedev.lab1.application.abstraction.ApplicationContext;
import ru.medvedev.lab1.application.application.services.modelServices.ComponentServiceImpl;
import ru.medvedev.lab1.application.contract.dto.ComponentDto;
import ru.medvedev.lab1.domain.exeptions.AccessDeniedException;
import ru.medvedev.lab1.domain.exeptions.EntityNotFoundException;
import ru.medvedev.lab1.domain.model.catalog.Component;
import ru.medvedev.lab1.domain.model.enums.ComponentType;
import ru.medvedev.lab1.domain.model.users.Client;
import ru.medvedev.lab1.domain.model.users.ShowroomManager;
import ru.medvedev.lab1.domain.model.users.WarehouseAdministrator;
import ru.medvedev.lab1.infrastructure.InMemoryApplicationContext;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class ComponentServiceImplTest {

    private ComponentServiceImpl componentService;
    private ApplicationContext context;

    private final String W_ADMIN_ID = "w-admin";
    private final String MANAGER_ID = "manager";
    private final String CLIENT_ID = "client";

    @BeforeEach
    void setUp() {
        context = new InMemoryApplicationContext();
        componentService = new ComponentServiceImpl(context);

        context.users().save(new WarehouseAdministrator(W_ADMIN_ID, "Склад"));
        context.users().save(new ShowroomManager(MANAGER_ID, "Менеджер"));
        context.users().save(new Client(CLIENT_ID, "Клиент"));

        context.components().save(new Component("c-1", ComponentType.WHEELS, "17 Base", BigDecimal.ZERO, Set.of("bmw-320i")));
        context.components().save(new Component("c-2", ComponentType.INTERIOR, "Leather", new BigDecimal("50000"), Set.of("bmw-320i")));
    }

    @Test
    void createComponent_ShouldSaveComponent_WhenWarehouseAdmin() {
        ComponentDto dto = new ComponentDto("new-1", "TRANSMISSION", "Auto 8AT", new BigDecimal("100000"), Set.of("bmw-320i"));

        componentService.createComponent(W_ADMIN_ID, dto);

        assertEquals(3, context.components().findAll().size());
        assertEquals("Auto 8AT", context.components().findById("new-1").get().name());
    }

    @Test
    void createComponent_ShouldThrowAccessDenied_WhenManager() {
        ComponentDto dto = new ComponentDto("new-2", "WHEELS", "18 Alloy", new BigDecimal("50000"), Set.of("model-1"));

        assertThrows(AccessDeniedException.class, () -> componentService.createComponent(MANAGER_ID, dto));
    }

    @Test
    void browseComponents_ShouldReturnAllComponents_WhenWarehouseAdmin() {
        List<ComponentDto> result = componentService.browseComponents(W_ADMIN_ID);

        assertNotNull(result);
        assertEquals(2, result.size());
    }

    @Test
    void browseComponents_ShouldThrowAccessDenied_WhenClient() {
        assertThrows(AccessDeniedException.class, () -> componentService.browseComponents(CLIENT_ID));
    }

    @Test
    void getComponent_ShouldReturnComponentDto_WhenExists() {
        ComponentDto result = componentService.getComponent(W_ADMIN_ID, "c-1");

        assertNotNull(result);
        assertEquals("c-1", result.id());
        assertEquals("17 Base", result.name());
        assertEquals("WHEELS", result.type());
    }

    @Test
    void getComponent_ShouldThrowEntityNotFound_WhenIdDoesNotExist() {
        assertThrows(EntityNotFoundException.class, () -> componentService.getComponent(W_ADMIN_ID, "fake-id"));
    }

    @Test
    void getComponent_ShouldThrowAccessDenied_WhenManager() {
        assertThrows(AccessDeniedException.class, () -> componentService.getComponent(MANAGER_ID, "c-1"));
    }
}