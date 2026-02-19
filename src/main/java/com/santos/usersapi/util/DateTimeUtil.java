package com.santos.usersapi.util;

import com.santos.usersapi.config.DateTimeConfig;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

@Component
public class DateTimeUtil {

    private final ZoneId MADAGASCAR_ZONE = ZoneId.of(DateTimeConfig.MADAGASCAR_TIMEZONE);
    private final DateTimeFormatter FORMATTER = DateTimeFormatter
            .ofPattern(DateTimeConfig.MADAGASCAR_DATE_TIME_FORMAT);

    /**
     * Obtiene la fecha y hora actual en Madagascar
     */
    public LocalDateTime nowInMadagascar() {
        return LocalDateTime.now(MADAGASCAR_ZONE);
    }

    /**
     * Convierte cualquier LocalDateTime a zona horaria de Madagascar
     */
    public LocalDateTime toMadagascarTimeZone(LocalDateTime dateTime) {
        if (dateTime == null)
            return null;

        // Asumimos que el dateTime viene en UTC/system zone y lo convertimos
        ZonedDateTime systemZoned = dateTime.atZone(ZoneId.systemDefault());
        ZonedDateTime madagascarZoned = systemZoned.withZoneSameInstant(MADAGASCAR_ZONE);
        return madagascarZoned.toLocalDateTime();
    }

    /**
     * Formatea una fecha al formato requerido: dd-MM-yyyy HH:mm
     */
    public String format(LocalDateTime dateTime) {
        if (dateTime == null)
            return null;
        return dateTime.format(FORMATTER);
    }

    /**
     * Parsea una fecha desde el formato requerido
     */
    public LocalDateTime parse(String dateTimeStr) {
        if (dateTimeStr == null || dateTimeStr.isBlank())
            return null;
        return LocalDateTime.parse(dateTimeStr, FORMATTER);
    }
}