package ru.medvedev.lab1.application.abstraction.repository;

import ru.medvedev.lab1.domain.model.vehicle.Car;

import java.util.List;
import java.util.Optional;

public interface CarRepository {
    Optional<Car> findById(String id);

    List<Car> findAll();

    void save(Car entity);

    void deleteById(String id);
}
