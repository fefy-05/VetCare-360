package com.vetcare360.service;

import java.util.Locale;

/** Utilidades para los filtros de búsqueda del módulo clínico. */
final class Busqueda {

    private Busqueda() {
    }

    /** Convierte un texto en patrón LIKE en minúsculas, o null si viene vacío. */
    static String patron(String texto) {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        return "%" + texto.trim().toLowerCase(Locale.ROOT) + "%";
    }

    static String limpiar(String texto) {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        return texto.trim();
    }
}
