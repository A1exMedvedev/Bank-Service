package ru.medvedev.tests.lab1;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.medvedev.lab1.application.abstraction.ApplicationContext;
import ru.medvedev.lab1.application.application.services.modelServices.TestDriveServiceImpl;
import ru.medvedev.lab1.application.contract.dto.TestDriveDto;
import ru.medvedev.lab1.domain.exeptions.AccessDeniedException;
import ru.medvedev.lab1.domain.exeptions.DomainValidationException;
import ru.medvedev.lab1.domain.model.enums.BodyType;
import ru.medvedev.lab1.domain.model.enums.DriveType;
import ru.medvedev.lab1.domain.model.enums.FuelType;
import ru.medvedev.lab1.domain.model.enums.TransmissionType;
import ru.medvedev.lab1.domain.model.users.Client;
import ru.medvedev.lab1.domain.model.users.ShowroomManager;
import ru.medvedev.lab1.domain.model.vehicle.Car;
import ru.medvedev.lab1.infrastructure.InMemoryApplicationContext;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class TestDriveServiceImplTest {

    private TestDriveServiceImpl testDriveService;
    private ApplicationContext context;

    private final String CLIENT_ID = "client-1";
    private final String MANAGER_ID = "manager-1";
    private final String CAR_ID = "car-1";

    @BeforeEach
    void setUp() {
        context = new InMemoryApplicationContext();
        testDriveService = new TestDriveServiceImpl(context);

        context.users().save(new Client(CLIENT_ID, "Клиент"));
        context.users().save(new ShowroomManager(MANAGER_ID, "Менеджер"));

        context.cars().save(new Car(
                CAR_ID,
                "BMW",
                "X5",
                BigDecimal.ZERO,
                BodyType.SEDAN,
                FuelType.PETROL,
                100,
                3.0,
                TransmissionType.AUTOMATIC,
                DriveType.AWD,
                "Black"
        ));
    }

    @Test
    void setTestDriveAvailability_ShouldUpdateCar_WhenManager() {
        testDriveService.setTestDriveAvailability(MANAGER_ID, CAR_ID, true);

        Car car = context.cars().findById(CAR_ID).get();
        assertTrue(car.isAvailableForTestDrive());
    }

    @Test
    void setTestDriveAvailability_ShouldThrowAccessDenied_WhenClient() {
        assertThrows(AccessDeniedException.class, () -> testDriveService.setTestDriveAvailability(CLIENT_ID, CAR_ID, true));
    }

    @Test
    void bookTestDrive_ShouldThrowException_WhenCarIsNotAvailable() {
        LocalDateTime futureTime = LocalDateTime.now().plusDays(1);

        assertThrows(DomainValidationException.class, () -> testDriveService.bookTestDrive(CLIENT_ID, CAR_ID, futureTime));
    }

    @Test
    void bookTestDrive_ShouldThrowException_WhenTimeIsInPast() {
        testDriveService.setTestDriveAvailability(MANAGER_ID, CAR_ID, true);
        LocalDateTime pastTime = LocalDateTime.now().minusDays(1);

        assertThrows(DomainValidationException.class, () -> testDriveService.bookTestDrive(CLIENT_ID, CAR_ID, pastTime));
    }

    @Test
    void bookTestDrive_ShouldSuccess_WhenValid() {
        testDriveService.setTestDriveAvailability(MANAGER_ID, CAR_ID, true);
        LocalDateTime futureTime = LocalDateTime.now().plusDays(1);

        testDriveService.bookTestDrive(CLIENT_ID, CAR_ID, futureTime);

        assertEquals(1, context.testDrives().findAll().size());
    }

    @Test
    void viewRequests_ShouldReturnList_WhenManager() {
        testDriveService.setTestDriveAvailability(MANAGER_ID, CAR_ID, true);
        testDriveService.bookTestDrive(CLIENT_ID, CAR_ID, LocalDateTime.now().plusDays(1));

        List<TestDriveDto> requests = testDriveService.viewRequests(MANAGER_ID);

        assertEquals(1, requests.size());
        assertEquals("Клиент", requests.get(0).clientName());
    }
}