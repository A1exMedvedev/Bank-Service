package ru.medvedev.lab1.application.contract.service.modelServices;

import ru.medvedev.lab1.application.contract.dto.TestDriveDto;

import java.time.LocalDateTime;
import java.util.List;

public interface TestDriveService {
    void bookTestDrive(String callerId, String carId, LocalDateTime time);

    void setTestDriveAvailability(String callerId, String carId, boolean isAvailable);

    List<TestDriveDto> viewRequests(String callerId);
}
