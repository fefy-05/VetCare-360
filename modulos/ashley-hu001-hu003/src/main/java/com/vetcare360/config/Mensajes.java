package com.vetcare360.config;

import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;

/**
 * Traduce claves de messages*.properties al idioma activo (ES/EN).
 * Los servicios del módulo clínico lanzan excepciones con una clave,
 * y los controladores la traducen con este componente.
 */
@Component
public class Mensajes {

    private final MessageSource messageSource;

    public Mensajes(MessageSource messageSource) {
        this.messageSource = messageSource;
    }

    public String get(String clave, Object... argumentos) {
        return messageSource.getMessage(clave, argumentos, clave,
                LocaleContextHolder.getLocale());
    }
}
