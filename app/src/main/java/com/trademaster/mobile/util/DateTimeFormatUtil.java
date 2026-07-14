package com.trademaster.mobile.util;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;

public final class DateTimeFormatUtil {

    private static final DateTimeFormatter DISPLAY_FORMAT =
            DateTimeFormatter.ofPattern("dd MMM yyyy, h:mm a", Locale.getDefault());

    private DateTimeFormatUtil() {
    }

    public static String formatBackendDateTime(String value) {
        if (value == null || value.trim().isEmpty()) {
            return "-";
        }
        String normalized = value.trim();
        try {
            return LocalDateTime.parse(normalized).format(DISPLAY_FORMAT);
        } catch (DateTimeParseException ignored) {
            return parseOffsetDateTime(normalized);
        }
    }

    private static String parseOffsetDateTime(String value) {
        try {
            return OffsetDateTime.parse(value).toLocalDateTime().format(DISPLAY_FORMAT);
        } catch (DateTimeParseException ignored) {
            return value;
        }
    }
}
