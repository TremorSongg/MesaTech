package com.mesatech.catalogo.service;

import com.mesatech.catalogo.entity.AuditoriaPrioridad;
import com.mesatech.catalogo.kafka.event.CambioPrioridadEvent;
import com.mesatech.catalogo.repository.AuditoriaPrioridadRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuditoriaService {

    private final AuditoriaPrioridadRepository repository;

    @Transactional
    public AuditoriaPrioridad procesarCambioPrioridad(CambioPrioridadEvent event,
                                                       int particion, long offset, String key) {
        // Normalizar: quitar espacios extremos y pasar a minúsculas
        String anteriorNorm = event.getNombreAnterior().trim().toLowerCase();
        String nuevoNorm    = event.getNombreNuevo().trim().toLowerCase();

        String resultado = anteriorNorm.equals(nuevoNorm)
                ? "CORRECCION_DE_FORMATO"
                : "REQUIERE_REVISION";

        AuditoriaPrioridad registro = new AuditoriaPrioridad();
        registro.setEventId(event.getEventId());
        registro.setPrioridadId(event.getPrioridadId());
        registro.setNombreAnterior(event.getNombreAnterior());
        registro.setNombreNuevo(event.getNombreNuevo());
        registro.setResultado(resultado);
        registro.setTopico("mesatech.prioridades.nombre");
        registro.setParticion(particion);
        registro.setOffsetMensaje(offset);
        registro.setKafkaKey(key);
        registro.setFechaEvento(event.getFechaCambio());
        registro.setFechaProcesado(LocalDateTime.now());
        return repository.save(registro);
    }
}
