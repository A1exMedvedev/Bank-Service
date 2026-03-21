package ru.medvedev.lab1.application.application.services.modelServices;

import ru.medvedev.lab1.application.abstraction.ApplicationContext;
import ru.medvedev.lab1.application.application.mapper.TestDriveMapper;
import ru.medvedev.lab1.application.application.services.BaseService;
import ru.medvedev.lab1.application.contract.dto.TestDriveDto;
import ru.medvedev.lab1.application.contract.service.modelServices.TestDriveService;
import ru.medvedev.lab1.domain.exeptions.EntityNotFoundException;
import ru.medvedev.lab1.domain.model.order.TestDriveRequest;
import ru.medvedev.lab1.domain.model.users.Client;
import ru.medvedev.lab1.domain.model.users.ShowroomManager;
import ru.medvedev.lab1.domain.model.users.SystemAdministrator;
import ru.medvedev.lab1.domain.model.vehicle.Car;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class TestDriveServiceImpl extends BaseService implements TestDriveService {
    public TestDriveServiceImpl(ApplicationContext context) {
        super(context);
    }

    @Override
    public void bookTestDrive(String callerId, String carId, LocalDateTime time) {
        Client client = (Client) requireAnyRole(callerId, Client.class, SystemAdministrator.class);
        Car car = context.cars().findById(carId).orElseThrow(() -> new EntityNotFoundException("Авто не найдено"));

        TestDriveRequest request = new TestDriveRequest(UUID.randomUUID().toString(), client, car, time);
        context.testDrives().save(request);
    }

    @Override
    public void setTestDriveAvailability(String callerId, String carId, boolean isAvailable) {
        requireAnyRole(callerId, ShowroomManager.class, SystemAdministrator.class);
        Car car = context.cars().findById(carId).orElseThrow();
        car.setAvailableForTestDrive(isAvailable);
        context.cars().save(car);
    }

    @Override
    public List<TestDriveDto> viewRequests(String callerId) {
        requireAnyRole(callerId, ShowroomManager.class, SystemAdministrator.class);
        return context.testDrives().findAll().stream()
                .map(TestDriveMapper::toDto)
                .toList();
    }
}
