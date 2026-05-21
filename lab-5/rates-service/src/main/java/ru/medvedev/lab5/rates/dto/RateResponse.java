package ru.medvedev.lab5.rates.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record RateResponse(
    String currency,
    BigDecimal rateToRub,
    Instant timestamp,
    boolean found
) {
    public static RateResponse notFound(String currency) {
        return new RateResponse(currency, null, null, false);
    }

    public static RateResponse of(String currency, BigDecimal rate, Instant ts) {
        return new RateResponse(currency, rate, ts, true);
    }
}
