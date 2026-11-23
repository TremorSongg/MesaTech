package com.mesatech.solicitudes.kafka.listener;

import com.mesatech.solicitudes.entity.SeguimientoSolicitud;
import com.mesatech.solicitudes.kafka.event.CambioEstadoEvent;
import com.mesatech.solicitudes.kafka.event.SolicitudCreadaEvent;
import com.mesatech.solicitudes.service.SeguimientoService;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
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

    private static final DateTimeFormatter UTC_FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'").withZone(ZoneOffset.UTC);
    private static final String SERVICE = "ms-solicitudes";
    private static final String GROUP = "mesatech-solicitudes-group";

    @KafkaListener(
            topics = "${app.kafka.topics.solicitudes-creadas}",
            groupId = "mesatech-solicitudes-group",
            concurrency = "${app.kafka.consumer.concurrency:3}",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void onSolicitudCreada(ConsumerRecord<String, SolicitudCreadaEvent> record) {
        SolicitudCreadaEvent event = record.value();
        String ts = UTC_FMT.format(Instant.now());

        Set<ConstraintViolation<SolicitudCreadaEvent>> violations = validator.validate(event);
        if (!violations.isEmpty()) {
            String motivo = violations.stream()
                    .map(v -> v.getPropertyPath() + ": " + v.getMessage())
                    .collect(Collectors.joining("; "));
            log.warn("{} | WARN | {} | {} | {} | {} | {} | {} | {} | RECHAZADO | campo_motivo={}",
                    ts, SERVICE, GROUP,
                    record.topic(), record.partition(), record.offset(),
                    record.key(), safeEventId(event), motivo);
            return;
        }

        SeguimientoSolicitud guardado = seguimientoService.procesarSolicitudCreada(
                event, record.partition(), record.offset(), record.key());

        log.info("{} | INFO | {} | {} | {} | {} | {} | {} | {} | {}",
                ts, SERVICE, GROUP,
                record.topic(), record.partition(), record.offset(),
                record.key(), guardado.getEventId(), guardado.getResultado());
    }

    @KafkaListener(
            topics = "${app.kafka.topics.solicitudes-estado}",
            groupId = "mesatech-solicitudes-group",
            concurrency = "${app.kafka.consumer.concurrency:3}",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void onCambioEstado(ConsumerRecord<String, CambioEstadoEvent> record) {
        CambioEstadoEvent event = record.value();
        String ts = UTC_FMT.format(Instant.now());

        Set<ConstraintViolation<CambioEstadoEvent>> violations = validator.validate(event);
        if (!violations.isEmpty()) {
            String motivo = violations.stream()
                    .map(v -> v.getPropertyPath() + ": " + v.getMessage())
                    .collect(Collectors.joining("; "));
            log.warn("{} | WARN | {} | {} | {} | {} | {} | {} | {} | RECHAZADO | campo_motivo={}",
                    ts, SERVICE, GROUP,
                    record.topic(), record.partition(), record.offset(),
                    record.key(), safeEventId(event), motivo);
            return;
        }

        SeguimientoSolicitud guardado = seguimientoService.procesarCambioEstado(
                event, record.partition(), record.offset(), record.key());

        log.info("{} | INFO | {} | {} | {} | {} | {} | {} | {} | {}",
                ts, SERVICE, GROUP,
                record.topic(), record.partition(), record.offset(),
                record.key(), guardado.getEventId(), guardado.getResultado());
    }

    private String safeEventId(Object event) {
        if (event instanceof SolicitudCreadaEvent e) return e.getEventId() != null ? e.getEventId() : "null";
        if (event instanceof CambioEstadoEvent e)    return e.getEventId() != null ? e.getEventId() : "null";
        return "null";
    }
}
