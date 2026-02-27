package ru.medvedev.tests.lab1;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.medvedev.lab1.application.abstraction.ApplicationContext;
import ru.medvedev.lab1.application.application.services.CatalogServiceImpl;
import ru.medvedev.lab1.application.contract.dto.CarDto;
import ru.medvedev.lab1.application.contract.request.CarFilterRequest;
import ru.medvedev.lab1.domain.exeptions.EntityNotFoundException;
import ru.medvedev.lab1.domain.model.enums.BodyType;
import ru.medvedev.lab1.domain.model.enums.DriveType;
import ru.medvedev.lab1.domain.model.enums.FuelType;
import ru.medvedev.lab1.domain.model.enums.TransmissionType;
import ru.medvedev.lab1.domain.model.users.Client;
import ru.medvedev.lab1.domain.model.vehicle.Car;
import ru.medvedev.lab1.infrastructure.InMemoryApplicationContext;


import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class CatalogServiceImplTest {

    private CatalogServiceImpl catalogService;
    private ApplicationContext context;
    private final String CLIENT_ID = "client-1";

    @BeforeEach
    void setUp() {
        context = new InMemoryApplicationContext();
        catalogService = new CatalogServiceImpl(context);

        context.users().save(new Client(CLIENT_ID, "Тест Клиент"));

        context.cars().save(new Car("car-1", "BMW", "X5", new BigDecimal("5000000"), BodyType.SEDAN, FuelType.DIESEL, 249, 3.0, TransmissionType.AUTOMATIC, DriveType.AWD, "Black"));
        context.cars().save(new Car("car-2", "BMW", "320i", new BigDecimal("3000000"), BodyType.SEDAN, FuelType.PETROL, 184, 2.0, TransmissionType.AUTOMATIC, DriveType.RWD, "White"));
        context.cars().save(new Car("car-3", "Lada", "Vesta", new BigDecimal("1500000"), BodyType.SEDAN, FuelType.PETROL, 106, 1.6, TransmissionType.MANUAL, DriveType.FWD, "White"));
    }

    @Test
    void browseCars_ShouldReturnAll_WhenFilterIsEmpty() {
        CarFilterRequest emptyFilter = new CarFilterRequest(null, null, null, null, null, null, null, null, null);
        List<CarDto> result = catalogService.browseCars(CLIENT_ID, emptyFilter);
        assertEquals(3, result.size());
    }

    @Test
    void browseCars_ShouldFilterByBrand() {
        CarFilterRequest filter = new CarFilterRequest(null, null, "BMW", null, null, null, null, null, null);
        List<CarDto> result = catalogService.browseCars(CLIENT_ID, filter);
        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(c -> c.brand().equals("BMW")));
    }

    @Test
    void browseCars_ShouldFilterByMaxPriceAndColor() {
        CarFilterRequest filter = new CarFilterRequest(new BigDecimal("3000000"), null, null, null, null, null, null, null, "White");
        List<CarDto> result = catalogService.browseCars(CLIENT_ID, filter);
        assertEquals(1, result.size());
    }

    @Test
    void getCar_ShouldReturnCarDto_WhenExists() {
        CarDto result = catalogService.getCar(CLIENT_ID, "car-1");
        assertNotNull(result);
        assertEquals("BMW", result.brand());
    }

    @Test
    void getCar_ShouldThrowException_WhenNotFound() {
        assertThrows(EntityNotFoundException.class, () -> catalogService.getCar(CLIENT_ID, "fake-id"));
    }
}