package ru.medvedev.lab1.infrastructure.repository;

import ru.medvedev.lab1.application.abstraction.repository.CarModelRepository;
import ru.medvedev.lab1.domain.model.catalog.CarModel;
import ru.medvedev.lab1.domain.model.vehicle.Car;

import java.util.*;

public class InMemoryCarModelRepository implements CarModelRepository {
    private final Map<String, CarModel> db = new HashMap<>();

    @Override
    public Optional<CarModel> findById(String id) {
        return Optional.ofNullable(db.get(id));
    }

    @Override
    public List<CarModel> findAll() {
        return new ArrayList<>(db.values());
    }

    @Override
    public void save(CarModel entity) {
        db.put(entity.id(), entity);
    }

    @Override
    public void deleteById(String id) {
        db.remove(id);
    }
}
