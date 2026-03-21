package ru.medvedev.lab1.infrastructure.repository;

import ru.medvedev.lab1.application.abstraction.repository.InStockOrderRepository;
import ru.medvedev.lab1.domain.model.order.CustomOrder;
import ru.medvedev.lab1.domain.model.order.InStockOrder;

import java.util.*;

public class InMemoryInStockOrderRepository implements InStockOrderRepository {
    private final Map<String, InStockOrder> db = new HashMap<>();

    @Override
    public Optional<InStockOrder> findById(String id) {
        return Optional.ofNullable(db.get(id));
    }

    @Override
    public List<InStockOrder> findAll() {
        return new ArrayList<>(db.values());
    }

    @Override
    public void save(InStockOrder entity) {
        db.put(entity.getId(), entity);
    }

    @Override
    public void deleteById(String id) {
        db.remove(id);
    }
}
