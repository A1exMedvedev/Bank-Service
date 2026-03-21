package ru.medvedev.lab1.infrastructure.repository;

import ru.medvedev.lab1.application.abstraction.repository.ComponentRepository;
import ru.medvedev.lab1.domain.model.catalog.Component;

import java.util.*;

public class InMemoryComponentRepository implements ComponentRepository {
    private final Map<String, Component> db = new HashMap<>();

    @Override
    public Optional<Component> findById(String id) {
        return Optional.ofNullable(db.get(id));
    }

    @Override
    public List<Component> findAll() {
        return new ArrayList<>(db.values());
    }

    @Override
    public void save(Component entity) {
        db.put(entity.id(), entity);
    }

    @Override
    public void deleteById(String id) {
        db.remove(id);
    }
}
