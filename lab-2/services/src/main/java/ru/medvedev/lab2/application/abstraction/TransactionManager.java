package ru.medvedev.lab2.application.abstraction;

import java.util.function.Supplier;

public interface TransactionManager {
    <T> T inTransaction(Supplier<T> action);
}
