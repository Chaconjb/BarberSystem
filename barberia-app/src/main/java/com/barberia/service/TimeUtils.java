package com.barberia.service;

import com.barberia.exception.ValidationException;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Utilidades de conversión de tiempo.
 * Requisitos: 14.1, 14.2, 14.3, 14.4, 14.5
 */
public class TimeUtils {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("HH:mm");

    private TimeUtils() {}

    /** Convierte "HH:mm" a minutos desde medianoche. */
    public static int timeToMinutes(String time) {
        LocalTime t = parse(time);
        return t.getHour() * 60 + t.getMinute();
    }

    /** Convierte minutos desde medianoche a "HH:mm". */
    public static String minutesToTime(int minutes) {
        if (minutes < 0 || minutes >= 1440) {
            throw new ValidationException("Minutos fuera de rango: " + minutes);
        }
        int h = minutes / 60;
        int m = minutes % 60;
        return String.format("%02d:%02d", h, m);
    }

    /** Calcula hora de fin sumando duración a hora de inicio. */
    public static String calculateEndTime(String startTime, int durationMinutes) {
        int start = timeToMinutes(startTime);
        int end = start + durationMinutes;
        if (end > 1439) {
            throw new ValidationException("La hora de fin excede las 23:59");
        }
        return minutesToTime(end);
    }

    public static LocalTime toLocalTime(String time) {
        return parse(time);
    }

    private static LocalTime parse(String time) {
        try {
            return LocalTime.parse(time, FMT);
        } catch (DateTimeParseException e) {
            throw new ValidationException("Formato de hora inválido: " + time + ". Use HH:mm");
        }
    }
}
