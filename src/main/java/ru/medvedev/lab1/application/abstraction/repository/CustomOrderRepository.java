package ru.medvedev.lab1.application.abstraction.repository;

import ru.medvedev.lab1.domain.model.order.CustomOrder;
import ru.medvedev.lab1.domain.model.order.InStockOrder;

import java.util.List;
import java.util.Optional;

public interface CustomOrderRepository {
    Optional<CustomOrder> findById(String id);

    List<CustomOrder> findAll();

    void save(CustomOrder entity);

    void deleteById(String id);
}
