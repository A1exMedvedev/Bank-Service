package ru.medvedev.lab5.kafka;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class RateCache {

    @Value("${app.rates.max-age-ms}")
    private long maxAgeMs;

    private final Map<String, BigDecimal> rates = new ConcurrentHashMap<>();
    private final Map<String, Instant> timestamps = new ConcurrentHashMap<>();

    public void put(String currency, BigDecimal rate, Instant timestamp) {
        rates.put(currency.toUpperCase(), rate);
        timestamps.put(currency.toUpperCase(), timestamp);
    }

    public Optional<BigDecimal> getFresh(String currency) {
        String key = currency.toUpperCase();
        Instant ts = timestamps.get(key);
        if (ts == null) return Optional.empty();
        boolean fresh = Instant.now().toEpochMilli() - ts.toEpochMilli() < maxAgeMs;
        return fresh ? Optional.ofNullable(rates.get(key)) : Optional.empty();
    }
}
