package ru.medvedev.lab5.kafka;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.medvedev.lab5.domain.exception.RateUnavailableException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class CurrencyService {

    private final RateCache rateCache;
    private final RateClient rateClient;

    public BigDecimal convertFromRub(BigDecimal rubAmount, String currency) {
        if ("RUB".equalsIgnoreCase(currency)) return rubAmount;

        BigDecimal rate = resolveRate(currency);
        return rubAmount.divide(rate, 2, RoundingMode.HALF_UP);
    }

    private BigDecimal resolveRate(String currency) {
        Optional<BigDecimal> cached = rateCache.getFresh(currency);
        if (cached.isPresent()) {
            log.debug("Using cached rate for {}: {}", currency, cached.get());
            return cached.get();
        }

        log.info("Cache miss for {}, fetching from rates-service via Kafka request-reply", currency);
        RateClient.FetchResult result = rateClient.fetchRate(currency);
        return switch (result.status()) {
            case FOUND -> result.rate();
            case NOT_FOUND -> throw new RateUnavailableException(
                "Валюта '%s' не поддерживается rates-service".formatted(currency));
            case UNAVAILABLE -> throw new RateUnavailableException(
                "rates-service недоступен — невозможно получить курс для '%s'".formatted(currency));
        };
    }
}
