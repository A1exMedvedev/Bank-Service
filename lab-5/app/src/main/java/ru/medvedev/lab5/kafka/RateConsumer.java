package ru.medvedev.lab5.kafka;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import ru.medvedev.lab5.kafka.dto.RateEvent;

@Slf4j
@Component
@RequiredArgsConstructor
public class RateConsumer {

    private final RateCache rateCache;

    @KafkaListener(topics = "exchange-rates", groupId = "bank-service-group")
    public void onRateEvent(RateEvent event) {
        rateCache.put(event.currency(), event.rateToRub(), event.timestamp());
        log.info("Получен курс из потока: {} = {} RUB", event.currency(), event.rateToRub());
    }
}
