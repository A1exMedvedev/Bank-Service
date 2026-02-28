package ru.medvedev.tests.lab1;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.medvedev.lab1.application.abstraction.ApplicationContext;
import ru.medvedev.lab1.application.application.services.modelServices.CarServiceImpl;
import ru.medvedev.lab1.application.contract.dto.CarDto;
import ru.medvedev.lab1.application.contract.request.CarFilterRequest;
import ru.medvedev.lab1.domain.exeptions.AccessDeniedException;
import ru.medvedev.lab1.domain.exeptions.EntityNotFoundException;
import ru.medvedev.lab1.domain.model.enums.BodyType;
import ru.medvedev.lab1.domain.model.enums.DriveType;
import ru.medvedev.lab1.domain.model.enums.FuelType;
import ru.medvedev.lab1.domain.model.enums.TransmissionType;
import ru.medvedev.lab1.domain.model.users.Client;
import ru.medvedev.lab1.domain.model.users.ShowroomManager;
import ru.medvedev.lab1.domain.model.users.WarehouseAdministrator;
import ru.medvedev.lab1.domain.model.vehicle.Car;
import ru.medvedev.lab1.infrastructure.InMemoryApplicationContext;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class CarServiceImplTest {

    private CarServiceImpl carService;
    private ApplicationContext context;
    private final String CLIENT_ID = "client-1";
    private final String W_ADMIN_ID = "w-admin";
    private final String MANAGER_ID = "manager";

    @BeforeEach
    void setUp() {
        context = new InMemoryApplicationContext();
        carService = new CarServiceImpl(context);

        context.users().save(new Client(CLIENT_ID, "Тест Клиент"));

        context.cars().save(new Car("car-1", "BMW", "X5", new BigDecimal("5000000"), BodyType.SEDAN, FuelType.DIESEL, 249, 3.0, TransmissionType.AUTOMATIC, DriveType.AWD, "Black"));
        context.cars().save(new Car("car-2", "BMW", "320i", new BigDecimal("3000000"), BodyType.SEDAN, FuelType.PETROL, 184, 2.0, TransmissionType.AUTOMATIC, DriveType.RWD, "White"));
        context.cars().save(new Car("car-3", "Lada", "Vesta", new BigDecimal("1500000"), BodyType.SEDAN, FuelType.PETROL, 106, 1.6, TransmissionType.MANUAL, DriveType.FWD, "White"));
        context.users().save(new WarehouseAdministrator(W_ADMIN_ID, "Склад"));
        context.users().save(new ShowroomManager(MANAGER_ID, "Менеджер"));
    }

    @Test
    void browseCars_ShouldReturnAll_WhenFilterIsEmpty() {
        CarFilterRequest emptyFilter = new CarFilterRequest(null, null, null, null, null, null, null, null, null);

        List<CarDto> result = carService.browseCars(CLIENT_ID, emptyFilter);

        assertEquals(3, result.size());
    }

    @Test
    void browseCars_ShouldFilterByBrand() {
        CarFilterRequest filter = new CarFilterRequest(null, "BMW", null, null, null, null, null, null, null);

        List<CarDto> result = carService.browseCars(CLIENT_ID, filter);

        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(c -> c.brand().equals("BMW")));
    }

    @Test
    void browseCars_ShouldFilterByPriceAndColor() {
        CarFilterRequest filter = new CarFilterRequest(new BigDecimal("3000000"), null, null, null, null, null, null, null, "White");

        List<CarDto> result = carService.browseCars(CLIENT_ID, filter);

        assertEquals(1, result.size());
        assertEquals("BMW", result.get(0).brand());
        assertEquals("320i", result.get(0).model());
    }

    @Test
    void getCar_ShouldReturnCarDto_WhenExists() {
        CarDto result = carService.getCar(CLIENT_ID, "car-1");

        assertNotNull(result);
        assertEquals("BMW", result.brand());
        assertEquals("X5", result.model());
    }

    @Test
    void getCar_ShouldThrowException_WhenNotFound() {
        assertThrows(EntityNotFoundException.class, () -> carService.getCar(CLIENT_ID, "fake-id"));
    }

    @Test
    void createCar_ShouldSaveCar_WhenWarehouseAdmin() {
        CarDto dto = new CarDto("new-1", "Audi", "A4", new BigDecimal("3000000"),
                "SEDAN", "PETROL", 190, 2.0, "AUTOMATIC", "FWD", "Black", false);

        carService.createCar(W_ADMIN_ID, dto);

        assertEquals(4, context.cars().findAll().size());
        assertNotNull(context.cars().findById("new-1").orElse(null));
        assertEquals("Audi", context.cars().findById("new-1").get().getBrand());
    }

    @Test
    void createCar_ShouldThrowAccessDenied_WhenManager() {
        CarDto dto = new CarDto("new-2", "Audi", "A4", BigDecimal.ZERO,
                "SEDAN", "PETROL", 190, 2.0, "AUTOMATIC", "FWD", "Black", false);

        assertThrows(AccessDeniedException.class, () -> carService.createCar(MANAGER_ID, dto));
    }
}