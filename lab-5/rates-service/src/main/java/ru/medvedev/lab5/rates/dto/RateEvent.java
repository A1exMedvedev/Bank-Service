package ru.medvedev.lab5.rates.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record RateEvent(
    String currency,
    BigDecimal rateToRub,
    Instant timestamp
) {}
