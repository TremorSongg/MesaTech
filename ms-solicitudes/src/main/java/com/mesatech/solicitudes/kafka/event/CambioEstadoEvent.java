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
public class CambioEstadoEvent {

    @NotBlank
    private String eventId;

    @NotNull
    @Positive
    private Long solicitudId;

    @NotBlank
    @Pattern(regexp = "CREADA|ASIGNADA|EN_PROCESO|RESUELTA|CERRADA|CANCELADA",
             message = "estadoAnterior debe ser un estado válido del sistema")
    private String estadoAnterior;

    @NotBlank
    @Pattern(regexp = "CREADA|ASIGNADA|EN_PROCESO|RESUELTA|CERRADA|CANCELADA",
             message = "nuevoEstado debe ser un estado válido del sistema")
    private String nuevoEstado;

    @NotNull
    private LocalDateTime fechaCambio;

    private String usuarioAsignado;
}
