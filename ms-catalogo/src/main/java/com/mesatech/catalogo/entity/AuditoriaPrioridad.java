package com.mesatech.catalogo.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "auditoria_prioridad")
@Data
@NoArgsConstructor
public class AuditoriaPrioridad {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String eventId;

    @Column(nullable = false)
    private Long prioridadId;

    @Column(nullable = false, length = 50)
    private String nombreAnterior;

    @Column(nullable = false, length = 50)
    private String nombreNuevo;

    // "REQUIERE_REVISION" o "CORRECCION_DE_FORMATO"
    @Column(nullable = false, length = 25)
    private String resultado;

    @Column(nullable = false, length = 100)
    private String topico;

    @Column(nullable = false)
    private Integer particion;

    @Column(nullable = false)
    private Long offsetMensaje;

    @Column(nullable = false, length = 50)
    private String kafkaKey;

    @Column(nullable = false)
    private LocalDateTime fechaEvento;

    @Column(nullable = false)
    private LocalDateTime fechaProcesado;
}
