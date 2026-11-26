package com.mesatech.catalogo.kafka.listener;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mesatech.catalogo.entity.AuditoriaPrioridad;
import com.mesatech.catalogo.kafka.event.CambioPrioridadEvent;
import com.mesatech.catalogo.service.AuditoriaService;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class PrioridadKafkaListener {

    private final AuditoriaService auditoriaService;
    private final Validator validator;
    private final ObjectMapper objectMapper;

    private static final DateTimeFormatter UTC_FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'").withZone(ZoneOffset.UTC);
    private static final String SERVICE = "ms-catalogo";
    private static final String GROUP = "mesatech-catalogo-group";

    @KafkaListener(
            topics = "${app.kafka.topics.prioridades-nombre}",
            groupId = "${spring.kafka.consumer.group-id}",
            concurrency = "${app.kafka.consumer.concurrency:3}"
    )
    public void onCambioPrioridad(
            @Payload String message,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            @Header(KafkaHeaders.OFFSET) long offset,
            @Header(value = KafkaHeaders.RECEIVED_KEY, required = false) String key) {

        String ts = UTC_FMT.format(Instant.now());
        CambioPrioridadEvent event;

        try {
            event = objectMapper.readValue(message, CambioPrioridadEvent.class);
        } catch (JsonProcessingException e) {
            log.warn("{} | WARN | {} | {} | mesatech.prioridades.nombre | {} | {} | {} | null | RECHAZADO | error_deserializacion={}",
                    ts, SERVICE, GROUP, partition, offset, key, e.getMessage());
            return;
        }

        Set<ConstraintViolation<CambioPrioridadEvent>> violations = validator.validate(event);
        if (!violations.isEmpty()) {
            String motivo = violations.stream()
                    .map(v -> v.getPropertyPath() + ": " + v.getMessage())
                    .collect(Collectors.joining("; "));
            log.warn("{} | WARN | {} | {} | mesatech.prioridades.nombre | {} | {} | {} | {} | RECHAZADO | campo_motivo={}",
                    ts, SERVICE, GROUP, partition, offset, key, event.getEventId(), motivo);
            return;
        }

        AuditoriaPrioridad guardado = auditoriaService.procesarCambioPrioridad(
                event, partition, offset, key);

        log.info("{} | INFO | {} | {} | mesatech.prioridades.nombre | {} | {} | {} | {} | {}",
                ts, SERVICE, GROUP, partition, offset, key,
                guardado.getEventId(), guardado.getResultado());
    }
}
