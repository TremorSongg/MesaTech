package com.mesatech.solicitudes.kafka.event;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SolicitudCreadaEvent {

    @NotBlank
    private String eventId;

    @NotNull
    @Positive
    private Long solicitudId;

    @NotBlank
    @Size(max = 200)
    private String titulo;

    @NotNull
    @Positive
    private Long prioridadId;

    @NotBlank
    @Size(max = 50)
    private String prioridadNombre;

    @NotNull
    @Min(1) @Max(10)
    private Integer prioridadNivel;

    @NotBlank
    private String usuarioSolicitante;

    @NotNull
    private LocalDateTime fechaCreacion;
}
