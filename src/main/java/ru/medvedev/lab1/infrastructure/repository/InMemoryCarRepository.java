package ru.medvedev.lab1.infrastructure.repository;

import ru.medvedev.lab1.application.abstraction.repository.CarRepository;
import ru.medvedev.lab1.domain.model.catalog.CarModel;
import ru.medvedev.lab1.domain.model.vehicle.Car;

import java.util.*;

public class InMemoryCarRepository implements CarRepository {
    private final Map<String, Car> db = new HashMap<>();

    @Override
    public Optional<Car> findById(String id) {
        return Optional.ofNullable(db.get(id));
    }

    @Override
    public List<Car> findAll() {
        return new ArrayList<>(db.values());
    }

    @Override
    public void save(Car entity) {
        db.put(entity.getId(), entity);
    }

    @Override
    public void deleteById(String id) {
        db.remove(id);
    }
}
