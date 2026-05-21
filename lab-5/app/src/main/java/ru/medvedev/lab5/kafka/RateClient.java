package ru.medvedev.lab5.kafka;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.requestreply.ReplyingKafkaTemplate;
import org.springframework.kafka.requestreply.RequestReplyFuture;
import org.springframework.stereotype.Component;
import ru.medvedev.lab5.kafka.dto.RateRequest;
import ru.medvedev.lab5.kafka.dto.RateResponse;

import java.math.BigDecimal;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
@RequiredArgsConstructor
public class RateClient {

    private static final String REQUEST_TOPIC = "rate-request";

    private final ReplyingKafkaTemplate<String, RateRequest, RateResponse> replyingTemplate;

    @Value("${app.rates.reply-timeout-ms}")
    private long replyTimeoutMs;

    public FetchResult fetchRate(String currency) {
        try {
            ProducerRecord<String, RateRequest> record =
                new ProducerRecord<>(REQUEST_TOPIC, currency, new RateRequest(currency));

            RequestReplyFuture<String, RateRequest, RateResponse> future =
                replyingTemplate.sendAndReceive(record);

            ConsumerRecord<String, RateResponse> response =
                future.get(replyTimeoutMs, TimeUnit.MILLISECONDS);

            RateResponse rateResponse = response.value();
            if (!rateResponse.found()) {
                log.warn("rates-service не знает валюту: {}", currency);
                return FetchResult.notFound();
            }
            log.info("Курс получен через request-reply: {} = {} RUB", currency, rateResponse.rateToRub());
            return FetchResult.found(rateResponse.rateToRub());

        } catch (Exception e) {
            log.error("rates-service недоступен для валюты {}: {}", currency, e.getMessage());
            return FetchResult.unavailable();
        }
    }

    public enum Status { FOUND, NOT_FOUND, UNAVAILABLE }

    public record FetchResult(Status status, BigDecimal rate) {
        public static FetchResult found(BigDecimal rate) { return new FetchResult(Status.FOUND, rate); }
        public static FetchResult notFound() { return new FetchResult(Status.NOT_FOUND, null); }
        public static FetchResult unavailable() { return new FetchResult(Status.UNAVAILABLE, null); }
    }
}
