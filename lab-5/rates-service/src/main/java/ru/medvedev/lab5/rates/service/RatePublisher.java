package ru.medvedev.lab5.rates.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import ru.medvedev.lab5.rates.dto.RateEvent;

import java.time.Instant;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class RatePublisher {

    private static final String TOPIC = "exchange-rates";
    private static final List<String> CURRENCIES = List.of("USD", "EUR", "CNY", "GBP");

    private final KafkaTemplate<String, RateEvent> kafkaTemplate;
    private final RateStore rateStore;

    @Scheduled(fixedDelayString = "${rates.publish-interval-ms}")
    public void publishRates() {
        for (String currency : CURRENCIES) {
            var rate = rateStore.nextRate(currency);
            var event = new RateEvent(currency, rate, Instant.now());
            kafkaTemplate.send(TOPIC, currency, event);
            log.info("Published rate: {} = {} RUB", currency, rate);
        }
    }
}
