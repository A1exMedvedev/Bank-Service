package ru.medvedev.tests.lab1;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.medvedev.lab1.application.abstraction.ApplicationContext;
import ru.medvedev.lab1.application.application.services.CreateServiceImpl;
import ru.medvedev.lab1.application.contract.dto.CarDto;
import ru.medvedev.lab1.application.contract.dto.ComponentDto;
import ru.medvedev.lab1.domain.exeptions.AccessDeniedException;
import ru.medvedev.lab1.domain.model.users.ShowroomManager;
import ru.medvedev.lab1.domain.model.users.WarehouseAdministrator;
import ru.medvedev.lab1.infrastructure.InMemoryApplicationContext;

import java.math.BigDecimal;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class CreateServiceImplTest {

    private CreateServiceImpl createService;
    private ApplicationContext context;

    private final String W_ADMIN_ID = "w-admin";
    private final String MANAGER_ID = "manager";

    @BeforeEach
    void setUp() {
        context = new InMemoryApplicationContext();
        createService = new CreateServiceImpl(context);

        context.users().save(new WarehouseAdministrator(W_ADMIN_ID, "Склад"));
        context.users().save(new ShowroomManager(MANAGER_ID, "Менеджер"));
    }

    @Test
    void createCar_ShouldSaveCar_WhenCreateAdmin() {
        CarDto dto = new CarDto(null, "Audi", "A4", new BigDecimal("3000000"), "SEDAN", "PETROL", 190, 2.0, "AUTOMATIC", "FWD", "Black", false);

        createService.createCar(W_ADMIN_ID, dto);

        assertEquals(1, context.cars().findAll().size());
        assertEquals("Audi", context.cars().findAll().get(0).getBrand());
    }

    @Test
    void createCar_ShouldThrowAccessDenied_WhenManager() {
        CarDto dto = new CarDto(null, "Audi", "A4", BigDecimal.ZERO, "SEDAN", "PETROL", 190, 2.0, "AUTOMATIC", "FWD", "Black", false);

        assertThrows(AccessDeniedException.class, () -> createService.createCar(MANAGER_ID, dto));
    }

    @Test
    void createComponent_ShouldSaveComponent_WhenCreateAdmin() {
        ComponentDto dto = new ComponentDto("12", "WHEELS", "18 Alloy", new BigDecimal("50000"), Set.of("model-1"));

        createService.createComponent(W_ADMIN_ID, dto);

        assertEquals(1, context.components().findAll().size());
        assertEquals("18 Alloy", context.components().findAll().get(0).name());
    }
}
