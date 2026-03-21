package ru.medvedev.lab1.infrastructure.repository;

import ru.medvedev.lab1.application.abstraction.repository.CustomOrderRepository;
import ru.medvedev.lab1.domain.model.order.CustomOrder;
import ru.medvedev.lab1.domain.model.order.InStockOrder;

import java.util.*;

public class InMemoryCustomOrderRepository implements CustomOrderRepository {
    private final Map<String, CustomOrder> db = new HashMap<>();


    @Override
    public Optional<CustomOrder> findById(String id) {
        return Optional.ofNullable(db.get(id));
    }

    @Override
    public List<CustomOrder> findAll() {
        return new ArrayList<>(db.values());
    }

    @Override
    public void save(CustomOrder entity) {
        db.put(entity.getId(), entity);
    }

    @Override
    public void deleteById(String id) {
        db.remove(id);
    }
}
