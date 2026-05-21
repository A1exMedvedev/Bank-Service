package ru.medvedev.lab5.rates.service;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class RateStore {

    private static final Map<String, BigDecimal> BASE_RATES = Map.of(
        "USD", new BigDecimal("90.00"),
        "EUR", new BigDecimal("98.00"),
        "CNY", new BigDecimal("12.50"),
        "GBP", new BigDecimal("114.00")
    );

    private final Map<String, BigDecimal> currentRates = new ConcurrentHashMap<>(BASE_RATES);
    private final Map<String, Instant> timestamps = new ConcurrentHashMap<>();

    public BigDecimal nextRate(String currency) {
        BigDecimal base = currentRates.getOrDefault(currency, BASE_RATES.get(currency));
        if (base == null) return null;
        double factor = 1.0 + (Math.random() * 0.06 - 0.03);
        BigDecimal newRate = base.multiply(BigDecimal.valueOf(factor)).setScale(2, RoundingMode.HALF_UP);
        currentRates.put(currency, newRate);
        timestamps.put(currency, Instant.now());
        return newRate;
    }

    public Optional<BigDecimal> getRate(String currency) {
        return Optional.ofNullable(currentRates.get(currency.toUpperCase()));
    }

    public Optional<Instant> getTimestamp(String currency) {
        return Optional.ofNullable(timestamps.get(currency.toUpperCase()));
    }
}
