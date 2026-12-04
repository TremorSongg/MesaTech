package com.mesatech.solicitudes.kafka.listener;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mesatech.solicitudes.entity.SeguimientoSolicitud;
import com.mesatech.solicitudes.kafka.event.CambioEstadoEvent;
import com.mesatech.solicitudes.kafka.event.CambioPrioridadSolicitudEvent;
import com.mesatech.solicitudes.kafka.event.SolicitudCreadaEvent;
import com.mesatech.solicitudes.service.SeguimientoService;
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
public class SolicitudKafkaListener {

    private final SeguimientoService seguimientoService;
    private final Validator validator;
    private final ObjectMapper objectMapper;

    private static final DateTimeFormatter UTC_FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'").withZone(ZoneOffset.UTC);
    private static final String SERVICE = "ms-solicitudes";
    private static final String GROUP = "mesatech-solicitudes-group";

    @KafkaListener(
            topics = "${app.kafka.topics.solicitudes-creadas}",
            groupId = "${spring.kafka.consumer.group-id}",
            concurrency = "${app.kafka.consumer.concurrency:3}"
    )
    public void onSolicitudCreada(
            @Payload String message,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            @Header(KafkaHeaders.OFFSET) long offset,
            @Header(value = KafkaHeaders.RECEIVED_KEY, required = false) String key) {

        String ts = UTC_FMT.format(Instant.now());
        SolicitudCreadaEvent event;

        try {
            event = objectMapper.readValue(message, SolicitudCreadaEvent.class);
        } catch (JsonProcessingException e) {
            log.warn("{} | WARN | {} | {} | mesatech.solicitudes.creadas | {} | {} | {} | null | RECHAZADO | error_deserializacion={}",
                    ts, SERVICE, GROUP, partition, offset, key, e.getMessage());
            return;
        }

        Set<ConstraintViolation<SolicitudCreadaEvent>> violations = validator.validate(event);
        if (!violations.isEmpty()) {
            String motivo = violations.stream()
                    .map(v -> v.getPropertyPath() + ": " + v.getMessage())
                    .collect(Collectors.joining("; "));
            log.warn("{} | WARN | {} | {} | mesatech.solicitudes.creadas | {} | {} | {} | {} | RECHAZADO | campo_motivo={}",
                    ts, SERVICE, GROUP, partition, offset, key, event.getEventId(), motivo);
            seguimientoService.registrarRechazado("mesatech.solicitudes.creadas", "CREADA",
                    event.getSolicitudId(), event.getEventId(), partition, offset, key);
            return;
        }

        SeguimientoSolicitud guardado = seguimientoService.procesarSolicitudCreada(
                event, partition, offset, key);

        log.info("{} | INFO | {} | {} | mesatech.solicitudes.creadas | {} | {} | {} | {} | {}",
                ts, SERVICE, GROUP, partition, offset, key,
                guardado.getEventId(), guardado.getResultado());
    }

    @KafkaListener(
            topics = "${app.kafka.topics.solicitudes-estado}",
            groupId = "${spring.kafka.consumer.group-id}",
            concurrency = "${app.kafka.consumer.concurrency:3}"
    )
    public void onCambioEstado(
            @Payload String message,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            @Header(KafkaHeaders.OFFSET) long offset,
            @Header(value = KafkaHeaders.RECEIVED_KEY, required = false) String key) {

        String ts = UTC_FMT.format(Instant.now());
        CambioEstadoEvent event;

        try {
            event = objectMapper.readValue(message, CambioEstadoEvent.class);
        } catch (JsonProcessingException e) {
            log.warn("{} | WARN | {} | {} | mesatech.solicitudes.estado | {} | {} | {} | null | RECHAZADO | error_deserializacion={}",
                    ts, SERVICE, GROUP, partition, offset, key, e.getMessage());
            return;
        }

        Set<ConstraintViolation<CambioEstadoEvent>> violations = validator.validate(event);
        if (!violations.isEmpty()) {
            String motivo = violations.stream()
                    .map(v -> v.getPropertyPath() + ": " + v.getMessage())
                    .collect(Collectors.joining("; "));
            log.warn("{} | WARN | {} | {} | mesatech.solicitudes.estado | {} | {} | {} | {} | RECHAZADO | campo_motivo={}",
                    ts, SERVICE, GROUP, partition, offset, key, event.getEventId(), motivo);
            seguimientoService.registrarRechazado("mesatech.solicitudes.estado", "CAMBIO_ESTADO",
                    event.getSolicitudId(), event.getEventId(), partition, offset, key);
            return;
        }

        SeguimientoSolicitud guardado = seguimientoService.procesarCambioEstado(
                event, partition, offset, key);

        log.info("{} | INFO | {} | {} | mesatech.solicitudes.estado | {} | {} | {} | {} | {}",
                ts, SERVICE, GROUP, partition, offset, key,
                guardado.getEventId(), guardado.getResultado());
    }

    @KafkaListener(
            topics = "${app.kafka.topics.solicitudes-prioridad}",
            groupId = "${spring.kafka.consumer.group-id}",
            concurrency = "${app.kafka.consumer.concurrency:3}"
    )
    public void onCambioPrioridad(
            @Payload String message,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            @Header(KafkaHeaders.OFFSET) long offset,
            @Header(value = KafkaHeaders.RECEIVED_KEY, required = false) String key) {

        String ts = UTC_FMT.format(Instant.now());
        CambioPrioridadSolicitudEvent event;

        try {
            event = objectMapper.readValue(message, CambioPrioridadSolicitudEvent.class);
        } catch (JsonProcessingException e) {
            log.warn("{} | WARN | {} | {} | mesatech.solicitudes.prioridad | {} | {} | {} | null | RECHAZADO | error_deserializacion={}",
                    ts, SERVICE, GROUP, partition, offset, key, e.getMessage());
            return;
        }

        Set<ConstraintViolation<CambioPrioridadSolicitudEvent>> violations = validator.validate(event);
        if (!violations.isEmpty()) {
            String motivo = violations.stream()
                    .map(v -> v.getPropertyPath() + ": " + v.getMessage())
                    .collect(Collectors.joining("; "));
            log.warn("{} | WARN | {} | {} | mesatech.solicitudes.prioridad | {} | {} | {} | {} | RECHAZADO | campo_motivo={}",
                    ts, SERVICE, GROUP, partition, offset, key, event.getEventId(), motivo);
            seguimientoService.registrarRechazado("mesatech.solicitudes.prioridad", "CAMBIO_PRIORIDAD",
                    event.getSolicitudId(), event.getEventId(), partition, offset, key);
            return;
        }

        SeguimientoSolicitud guardado = seguimientoService.procesarCambioPrioridad(
                event, partition, offset, key);

        log.info("{} | INFO | {} | {} | mesatech.solicitudes.prioridad | {} | {} | {} | {} | {}",
                ts, SERVICE, GROUP, partition, offset, key,
                guardado.getEventId(), guardado.getResultado());
    }
}
