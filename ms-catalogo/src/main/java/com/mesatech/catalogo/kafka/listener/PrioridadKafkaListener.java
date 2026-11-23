package com.mesatech.catalogo.kafka.listener;

import com.mesatech.catalogo.entity.AuditoriaPrioridad;
import com.mesatech.catalogo.kafka.event.CambioPrioridadEvent;
import com.mesatech.catalogo.service.AuditoriaService;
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
public class PrioridadKafkaListener {

    private final AuditoriaService auditoriaService;
    private final Validator validator;

    private static final DateTimeFormatter UTC_FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'").withZone(ZoneOffset.UTC);
    private static final String SERVICE = "ms-catalogo";
    private static final String GROUP = "mesatech-catalogo-group";

    @KafkaListener(
            topics = "${app.kafka.topics.prioridades-nombre}",
            groupId = "mesatech-catalogo-group",
            concurrency = "${app.kafka.consumer.concurrency:3}",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void onCambioPrioridad(ConsumerRecord<String, CambioPrioridadEvent> record) {
        CambioPrioridadEvent event = record.value();
        String ts = UTC_FMT.format(Instant.now());

        Set<ConstraintViolation<CambioPrioridadEvent>> violations = validator.validate(event);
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

        AuditoriaPrioridad guardado = auditoriaService.procesarCambioPrioridad(
                event, record.partition(), record.offset(), record.key());

        log.info("{} | INFO | {} | {} | {} | {} | {} | {} | {} | {}",
                ts, SERVICE, GROUP,
                record.topic(), record.partition(), record.offset(),
                record.key(), guardado.getEventId(), guardado.getResultado());
    }

    private String safeEventId(CambioPrioridadEvent event) {
        return event != null && event.getEventId() != null ? event.getEventId() : "null";
    }
}
