package ru.medvedev.lab1.application.abstraction.repository;

import ru.medvedev.lab1.domain.model.order.TestDriveRequest;

import java.util.List;
import java.util.Optional;

public interface TestDriveRepository {
    Optional<TestDriveRequest> findById(String id);

    List<TestDriveRequest> findAll();

    void save(TestDriveRequest entity);

    void deleteById(String id);
}
