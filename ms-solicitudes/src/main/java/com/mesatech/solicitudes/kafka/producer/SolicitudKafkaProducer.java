package com.mesatech.solicitudes.kafka.producer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mesatech.solicitudes.kafka.event.CambioEstadoEvent;
import com.mesatech.solicitudes.kafka.event.CambioPrioridadSolicitudEvent;
import com.mesatech.solicitudes.kafka.event.SolicitudCreadaEvent;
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
public class SolicitudKafkaProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    @Value("${app.kafka.topics.solicitudes-creadas}")
    private String topicCreadas;

    @Value("${app.kafka.topics.solicitudes-estado}")
    private String topicEstado;

    @Value("${app.kafka.topics.solicitudes-prioridad}")
    private String topicPrioridad;

    public void publicarSolicitudCreada(SolicitudCreadaEvent event) {
        String key = event.getSolicitudId().toString();
        String json;
        try {
            json = objectMapper.writeValueAsString(event);
        } catch (JsonProcessingException e) {
            log.error("KAFKA_SERIALIZE_FAIL | topic={} | key={} | eventId={} | error={}",
                    topicCreadas, key, event.getEventId(), e.getMessage());
            return;
        }
        CompletableFuture<SendResult<String, String>> future =
                kafkaTemplate.send(topicCreadas, key, json);

        future.whenComplete((result, ex) -> {
            if (ex != null) {
                log.error("KAFKA_SEND_FAIL | topic={} | key={} | eventId={} | error={}",
                        topicCreadas, key, event.getEventId(), ex.getMessage());
            } else {
                log.info("KAFKA_SEND_OK | topic={} | partition={} | offset={} | key={} | eventId={}",
                        topicCreadas,
                        result.getRecordMetadata().partition(),
                        result.getRecordMetadata().offset(),
                        key,
                        event.getEventId());
            }
        });
    }

    public void publicarCambioPrioridad(CambioPrioridadSolicitudEvent event) {
        String key = event.getSolicitudId().toString();
        String json;
        try {
            json = objectMapper.writeValueAsString(event);
        } catch (JsonProcessingException e) {
            log.error("KAFKA_SERIALIZE_FAIL | topic={} | key={} | eventId={} | error={}",
                    topicPrioridad, key, event.getEventId(), e.getMessage());
            return;
        }
        kafkaTemplate.send(topicPrioridad, key, json).whenComplete((result, ex) -> {
            if (ex != null) {
                log.error("KAFKA_SEND_FAIL | topic={} | key={} | eventId={} | error={}",
                        topicPrioridad, key, event.getEventId(), ex.getMessage());
            } else {
                log.info("KAFKA_SEND_OK | topic={} | partition={} | offset={} | key={} | eventId={}",
                        topicPrioridad, result.getRecordMetadata().partition(),
                        result.getRecordMetadata().offset(), key, event.getEventId());
            }
        });
    }

    public void publicarCambioEstado(CambioEstadoEvent event) {
        String key = event.getSolicitudId().toString();
        String json;
        try {
            json = objectMapper.writeValueAsString(event);
        } catch (JsonProcessingException e) {
            log.error("KAFKA_SERIALIZE_FAIL | topic={} | key={} | eventId={} | error={}",
                    topicEstado, key, event.getEventId(), e.getMessage());
            return;
        }
        CompletableFuture<SendResult<String, String>> future =
                kafkaTemplate.send(topicEstado, key, json);

        future.whenComplete((result, ex) -> {
            if (ex != null) {
                log.error("KAFKA_SEND_FAIL | topic={} | key={} | eventId={} | error={}",
                        topicEstado, key, event.getEventId(), ex.getMessage());
            } else {
                log.info("KAFKA_SEND_OK | topic={} | partition={} | offset={} | key={} | eventId={}",
                        topicEstado,
                        result.getRecordMetadata().partition(),
                        result.getRecordMetadata().offset(),
                        key,
                        event.getEventId());
            }
        });
    }
}
