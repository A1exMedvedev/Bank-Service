package ru.medvedev.lab1.application.abstraction.repository;

import ru.medvedev.lab1.domain.model.order.InStockOrder;

import java.util.List;
import java.util.Optional;

public interface InStockOrderRepository {
    Optional<InStockOrder> findById(String id);

    List<InStockOrder> findAll();

    void save(InStockOrder entity);

    void deleteById(String id);
}
