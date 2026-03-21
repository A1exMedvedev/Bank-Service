package ru.medvedev.lab1.application.abstraction.repository;

import ru.medvedev.lab1.domain.model.catalog.Component;

import java.util.List;
import java.util.Optional;

public interface ComponentRepository {
    Optional<Component> findById(String id);

    List<Component> findAll();

    void save(Component entity);

    void deleteById(String id);
}
