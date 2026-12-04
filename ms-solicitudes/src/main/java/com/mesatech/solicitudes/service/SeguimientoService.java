package com.mesatech.solicitudes.service;

import com.mesatech.solicitudes.entity.SeguimientoSolicitud;
import com.mesatech.solicitudes.kafka.event.CambioEstadoEvent;
import com.mesatech.solicitudes.kafka.event.CambioPrioridadSolicitudEvent;
import com.mesatech.solicitudes.kafka.event.SolicitudCreadaEvent;
import com.mesatech.solicitudes.repository.SeguimientoSolicitudRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class SeguimientoService {

    private final SeguimientoSolicitudRepository repository;

    // prioridadNivel == 1 es la prioridad más alta → atención preferente
    private static final int NIVEL_ALTA_PRIORIDAD = 1;

    @Transactional
    public SeguimientoSolicitud procesarSolicitudCreada(SolicitudCreadaEvent event,
                                                        int particion, long offset, String key) {
        String resultado = event.getPrioridadNivel() <= NIVEL_ALTA_PRIORIDAD
                ? "ATENCION_PREFERENTE"
                : "ATENCION_NORMAL";

        SeguimientoSolicitud registro = new SeguimientoSolicitud();
        registro.setEventId(event.getEventId());
        registro.setSolicitudId(event.getSolicitudId());
        registro.setTipoEvento("CREADA");
        registro.setPrioridadNivel(event.getPrioridadNivel());
        registro.setResultado(resultado);
        registro.setTopico("mesatech.solicitudes.creadas");
        registro.setParticion(particion);
        registro.setOffsetMensaje(offset);
        registro.setKafkaKey(key);
        registro.setFechaEvento(event.getFechaCreacion());
        registro.setFechaProcesado(LocalDateTime.now());
        return repository.save(registro);
    }

    @Transactional
    public SeguimientoSolicitud procesarCambioEstado(CambioEstadoEvent event,
                                                     int particion, long offset, String key) {
        boolean salioDe = "RESUELTA".equals(event.getNuevoEstado())
                || "CERRADA".equals(event.getNuevoEstado());
        String resultado = salioDe ? "SALIO_DE_ATENCION" : "CONTINUA_EN_SEGUIMIENTO";

        SeguimientoSolicitud registro = new SeguimientoSolicitud();
        registro.setEventId(event.getEventId());
        registro.setSolicitudId(event.getSolicitudId());
        registro.setTipoEvento("CAMBIO_ESTADO");
        registro.setEstadoAnterior(event.getEstadoAnterior());
        registro.setNuevoEstado(event.getNuevoEstado());
        registro.setResultado(resultado);
        registro.setTopico("mesatech.solicitudes.estado");
        registro.setParticion(particion);
        registro.setOffsetMensaje(offset);
        registro.setKafkaKey(key);
        registro.setFechaEvento(event.getFechaCambio());
        registro.setFechaProcesado(LocalDateTime.now());
        return repository.save(registro);
    }

    @Transactional
    public void registrarRechazado(String topico, String tipoEvento,
                                   Long solicitudId, String eventId,
                                   int particion, long offset, String key) {
        SeguimientoSolicitud registro = new SeguimientoSolicitud();
        registro.setEventId(eventId != null ? eventId : "RECHAZADO-" + offset);
        registro.setSolicitudId(solicitudId != null ? solicitudId : 0L);
        registro.setTipoEvento(tipoEvento);
        registro.setResultado("RECHAZADO");
        registro.setTopico(topico);
        registro.setParticion(particion);
        registro.setOffsetMensaje(offset);
        registro.setKafkaKey(key != null ? key : "UNKNOWN");
        registro.setFechaEvento(LocalDateTime.now());
        registro.setFechaProcesado(LocalDateTime.now());
        repository.save(registro);
    }

    @Transactional
    public SeguimientoSolicitud procesarCambioPrioridad(CambioPrioridadSolicitudEvent event,
                                                        int particion, long offset, String key) {
        boolean subio = event.getNuevaPrioridadNivel() < event.getPrioridadAnteriorNivel();
        String resultado = subio ? "PRIORIDAD_AUMENTADA" : "PRIORIDAD_REDUCIDA";

        SeguimientoSolicitud registro = new SeguimientoSolicitud();
        registro.setEventId(event.getEventId());
        registro.setSolicitudId(event.getSolicitudId());
        registro.setTipoEvento("CAMBIO_PRIORIDAD");
        // Reutilizamos estadoAnterior/nuevoEstado para los nombres de prioridad
        registro.setEstadoAnterior(event.getPrioridadAnteriorNombre());
        registro.setNuevoEstado(event.getNuevaPrioridadNombre());
        registro.setPrioridadNivel(event.getNuevaPrioridadNivel());
        registro.setResultado(resultado);
        registro.setTopico("mesatech.solicitudes.prioridad");
        registro.setParticion(particion);
        registro.setOffsetMensaje(offset);
        registro.setKafkaKey(key);
        registro.setFechaEvento(event.getFechaCambio());
        registro.setFechaProcesado(LocalDateTime.now());
        return repository.save(registro);
    }
}
