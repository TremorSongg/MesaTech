package com.mesatech.catalogo.kafka.producer;

import com.mesatech.catalogo.kafka.event.CambioPrioridadEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

@Slf4j
@Component
@RequiredArgsConstructor
public class PrioridadKafkaProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${app.kafka.topics.prioridades-nombre}")
    private String topic;

    public void publicarCambioPrioridad(CambioPrioridadEvent event) {
        String key = event.getPrioridadId().toString();
        CompletableFuture<SendResult<String, Object>> future =
                kafkaTemplate.send(topic, key, event);

        future.whenComplete((result, ex) -> {
            if (ex != null) {
                log.error("KAFKA_SEND_FAIL | topic={} | key={} | eventId={} | error={}",
                        topic, key, event.getEventId(), ex.getMessage());
            } else {
                log.info("KAFKA_SEND_OK | topic={} | partition={} | offset={} | key={} | eventId={}",
                        topic,
                        result.getRecordMetadata().partition(),
                        result.getRecordMetadata().offset(),
                        key,
                        event.getEventId());
            }
        });
    }
}
