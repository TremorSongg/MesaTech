package com.mesatech.solicitudes.kafka.event;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CambioPrioridadSolicitudEvent {

    @NotBlank
    private String eventId;

    @NotNull @Positive
    private Long solicitudId;

    @NotNull
    private Long prioridadAnteriorId;
    @NotBlank
    private String prioridadAnteriorNombre;
    @NotNull
    private Integer prioridadAnteriorNivel;

    @NotNull
    private Long nuevaPrioridadId;
    @NotBlank
    private String nuevaPrioridadNombre;
    @NotNull
    private Integer nuevaPrioridadNivel;

    @NotNull
    private LocalDateTime fechaCambio;
}
