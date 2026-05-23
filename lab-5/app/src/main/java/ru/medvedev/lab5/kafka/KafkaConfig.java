package ru.medvedev.lab5.kafka;

import org.apache.kafka.common.serialization.StringDeserializer;
import org.springframework.boot.autoconfigure.kafka.KafkaProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.core.ProducerFactory;
import org.springframework.kafka.listener.ContainerProperties;
import org.springframework.kafka.listener.KafkaMessageListenerContainer;
import org.springframework.kafka.requestreply.ReplyingKafkaTemplate;
import org.springframework.kafka.support.serializer.JsonDeserializer;
import ru.medvedev.lab5.kafka.dto.RateRequest;
import ru.medvedev.lab5.kafka.dto.RateResponse;

@Configuration
public class KafkaConfig {

    @Bean
    public ReplyingKafkaTemplate<String, RateRequest, RateResponse> replyingKafkaTemplate(
            ProducerFactory<String, RateRequest> pf, KafkaProperties props) {

        var responseDeserializer = new JsonDeserializer<>(RateResponse.class, false);
        responseDeserializer.addTrustedPackages("*");

        var cfg = new java.util.HashMap<>(props.buildConsumerProperties(null));
        cfg.keySet().removeIf(k -> k.startsWith("spring.json."));

        var replyConsumerFactory = new DefaultKafkaConsumerFactory<String, RateResponse>(
                cfg, new StringDeserializer(), responseDeserializer);

        var containerProps = new ContainerProperties("rate-reply");
        containerProps.setGroupId("bank-reply-group");
        var replyContainer = new KafkaMessageListenerContainer<>(replyConsumerFactory, containerProps);

        return new ReplyingKafkaTemplate<>(pf, replyContainer);
    }
}
