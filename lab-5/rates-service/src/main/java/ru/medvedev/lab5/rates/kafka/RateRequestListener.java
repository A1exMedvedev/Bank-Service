package ru.medvedev.lab5.rates.kafka;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Component;
import ru.medvedev.lab5.rates.dto.RateRequest;
import ru.medvedev.lab5.rates.dto.RateResponse;
import ru.medvedev.lab5.rates.service.RateStore;

import java.time.Instant;

@Slf4j
@Component
@RequiredArgsConstructor
public class RateRequestListener {

    private final RateStore rateStore;

    @KafkaListener(topics = "rate-request", groupId = "rates-service-reply-group")
    @SendTo
    public RateResponse handleRateRequest(RateRequest request) {
        String currency = request.currency().toUpperCase();
        log.info("Received rate request for: {}", currency);

        return rateStore.getRate(currency)
            .map(rate -> RateResponse.of(currency, rate,
                rateStore.getTimestamp(currency).orElse(Instant.now())))
            .orElseGet(() -> {
                log.warn("Unknown currency requested: {}", currency);
                return RateResponse.notFound(currency);
            });
    }
}
