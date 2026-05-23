package ru.medvedev.lab5.kafka.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record RateResponse(
    String currency,
    BigDecimal rateToRub,
    Instant timestamp,
    boolean found
) {}
