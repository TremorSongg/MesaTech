package com.mesatech.catalogo.repository;

import com.mesatech.catalogo.entity.AuditoriaPrioridad;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AuditoriaPrioridadRepository extends JpaRepository<AuditoriaPrioridad, Long> {
    List<AuditoriaPrioridad> findByPrioridadIdOrderByFechaProcesadoAsc(Long prioridadId);
    List<AuditoriaPrioridad> findByEventId(String eventId);
    List<AuditoriaPrioridad> findTop20ByOrderByFechaProcesadoDesc();
}
