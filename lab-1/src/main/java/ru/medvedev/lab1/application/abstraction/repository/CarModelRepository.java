package ru.medvedev.lab1.application.abstraction.repository;

import ru.medvedev.lab1.domain.model.catalog.CarModel;

import java.util.List;
import java.util.Optional;

public interface CarModelRepository {
    Optional<CarModel> findById(String id);

    List<CarModel> findAll();

    void save(CarModel entity);

    void deleteById(String id);
}
