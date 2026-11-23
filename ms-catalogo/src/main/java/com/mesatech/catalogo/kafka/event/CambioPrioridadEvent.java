package com.mesatech.catalogo.kafka.event;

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
public class CambioPrioridadEvent {

    @NotBlank
    private String eventId;

    @NotNull
    @Positive
    private Long prioridadId;

    @NotBlank
    @Size(max = 50)
    private String nombreAnterior;

    @NotBlank
    @Size(max = 50)
    private String nombreNuevo;

    @NotNull
    private LocalDateTime fechaCambio;
}
