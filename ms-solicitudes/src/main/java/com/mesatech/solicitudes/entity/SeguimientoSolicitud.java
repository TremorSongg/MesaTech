package com.mesatech.solicitudes.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "seguimiento_solicitud")
@Data
@NoArgsConstructor
public class SeguimientoSolicitud {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String eventId;

    @Column(nullable = false)
    private Long solicitudId;

    // "CREADA" o "CAMBIO_ESTADO"
    @Column(nullable = false, length = 20)
    private String tipoEvento;

    // Para CREADA: nivel de prioridad evaluado
    private Integer prioridadNivel;

    // Para CAMBIO_ESTADO: estados involucrados
    @Column(length = 20)
    private String estadoAnterior;

    @Column(length = 20)
    private String nuevoEstado;

    // Resultado de la regla de negocio
    @Column(nullable = false, length = 30)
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
