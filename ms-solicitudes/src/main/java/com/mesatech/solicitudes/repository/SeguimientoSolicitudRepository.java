package com.mesatech.solicitudes.repository;

import com.mesatech.solicitudes.entity.SeguimientoSolicitud;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SeguimientoSolicitudRepository extends JpaRepository<SeguimientoSolicitud, Long> {
    List<SeguimientoSolicitud> findBySolicitudIdOrderByFechaProcesadoAsc(Long solicitudId);
    List<SeguimientoSolicitud> findByEventId(String eventId);
    List<SeguimientoSolicitud> findTop20ByOrderByFechaProcesadoDesc();
}
