package ru.medvedev.lab1.infrastructure.repository;

import ru.medvedev.lab1.application.abstraction.repository.TestDriveRepository;
import ru.medvedev.lab1.domain.model.order.TestDriveRequest;

import java.util.*;

public class InMemoryTestDriveRepository implements TestDriveRepository {
    private final Map<String, TestDriveRequest> db = new HashMap<>();

    @Override
    public Optional<TestDriveRequest> findById(String id) {
        return Optional.ofNullable(db.get(id));
    }

    @Override
    public List<TestDriveRequest> findAll() {
        return new ArrayList<>(db.values());
    }

    @Override
    public void save(TestDriveRequest entity) {
        db.put(entity.getId(), entity);
    }

    @Override
    public void deleteById(String id) {
        db.remove(id);
    }
}
