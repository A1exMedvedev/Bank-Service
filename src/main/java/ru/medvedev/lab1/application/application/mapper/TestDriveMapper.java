package ru.medvedev.lab1.application.application.mapper;

import ru.medvedev.lab1.application.contract.dto.TestDriveDto;
import ru.medvedev.lab1.domain.model.order.TestDriveRequest;

public final class TestDriveMapper {
    private TestDriveMapper() {
    }

    public static TestDriveDto toDto(TestDriveRequest req) {
        return new TestDriveDto(
                req.getId(),
                req.getClient().fullName(),
                req.getCar().getBrand() + " " + req.getCar().getModel(),
                req.getStartTime()
        );
    }
}
