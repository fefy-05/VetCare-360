package com.vetcare360.domain;

import java.time.LocalDateTime;

/**
 * Elemento de la línea de tiempo del historial clínico (no es una entidad).
 * tipo: CONSULTA o VACUNA.
 */
public record EventoClinico(
        LocalDateTime fecha,
        String tipo,
        String titulo,
        String detalle,
        String veterinario) {
}
