package ies.puesto.juegos.controller.api;

import jakarta.validation.constraints.*;

public record JuegoRequest(
        @NotBlank @Size(max = 120) String nombre,
        @NotBlank @Size(max = 60) String categoria,
        @NotNull @Min(0) @Max(1_000_000) Integer precioCentimos,
        @NotNull @Min(1) @Max(20) Integer minJugadores,
        @NotNull @Min(1) @Max(20) Integer maxJugadores,
        @NotNull @Min(1) @Max(600) Integer duracionMinutos) {
}
