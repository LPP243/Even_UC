package com.example.projetfinal20.utils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;

public final class DateUtils {

    private static final DateTimeFormatter API_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss", Locale.US);

    private static final DateTimeFormatter DISPLAY_FORMATTER =
            DateTimeFormatter.ofPattern("d MMM yyyy 'à' HH:mm", Locale.CANADA_FRENCH);

    private DateUtils() {
    }

    public static String formatForApi(LocalDateTime dateTime) {
        if (dateTime == null) {
            return null;
        }
        return dateTime.format(API_FORMATTER);
    }

    public static LocalDateTime parseApiDate(String isoDate) {
        if (isoDate == null || isoDate.trim().isEmpty()) {
            return null;
        }
        try {
            return LocalDateTime.parse(isoDate.trim());
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    public static String formatForDisplay(String isoDate) {
        LocalDateTime parsed = parseApiDate(isoDate);
        if (parsed == null) {
            return isoDate != null ? isoDate : "";
        }
        return parsed.format(DISPLAY_FORMATTER);
    }

    public static String formatForDisplay(LocalDateTime dateTime) {
        if (dateTime == null) {
            return "";
        }
        return dateTime.format(DISPLAY_FORMATTER);
    }

    public static boolean isEventNotStartedYet(String isoDateDebut) {
        LocalDateTime debut = parseApiDate(isoDateDebut);
        return debut != null && debut.isAfter(LocalDateTime.now());
    }
}
