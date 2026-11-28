package com.mesatech.solicitudes.repository;

import com.mesatech.solicitudes.entity.SeguimientoSolicitud;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface SeguimientoSolicitudRepository extends JpaRepository<SeguimientoSolicitud, Long> {
    List<SeguimientoSolicitud> findBySolicitudIdOrderByFechaProcesadoAsc(Long solicitudId);
    List<SeguimientoSolicitud> findByEventId(String eventId);
    List<SeguimientoSolicitud> findTop20ByOrderByFechaProcesadoDesc();

    @Query(value = "SELECT * FROM seguimiento_solicitud WHERE solicitud_id IN :ids ORDER BY fecha_procesado DESC LIMIT 20", nativeQuery = true)
    List<SeguimientoSolicitud> findTop20BySolicitudIds(@Param("ids") List<Long> ids);
}
