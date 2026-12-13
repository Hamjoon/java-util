package com.cedarsoftware.util.convert;

import java.time.*;
import java.time.format.DateTimeParseException;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.Date;

class LocalDateTimeConversions_toLocalDateTime_Test {

    /**
     * Shared {@link Converter} instance used by all tests.
     */
    private static Converter converter;

    /**
     * Shared {@link Converter} instance used by the majority of tests (null is also allowed).
     */
    private static Converter sharedConverter;

    // ≈ 2001‑09‑09
    private static final long MIN_EPOCH_MILLIS_FOR_LONG = 1_000_000_000_000L;

    //     @BeforeAll
    static void setupBeforeAll() {
        // The real Converter may not be required for these tests; using null is sufficient.
        // If a default constructor exists, it could be used instead.
        converter = null;
    }

    /**
     * Convert {@code source} to a {@link LocalDateTime}.
     *
     * @param source    the object to convert; may be {@code null}
     * @param converter a {@link Converter} that can be used as a fallback; may be {@code null}
     * @return a {@code LocalDateTime} representation of {@code source} or {@code null}
     * @throws IllegalArgumentException if the source type is not supported
     * @throws DateTimeParseException   if a {@code String} cannot be parsed
     * @throws DateTimeException        if a {@code Date} is out of the range that
     *                                   can be represented by {@code LocalDateTime}
     */
    public static LocalDateTime toLocalDateTime(Object source, Converter converter) {
        // 1. null handling – contract expects null result.
        if (source == null) {
            return null;
        }
        // 2. Direct LocalDateTime – nothing to do.
        if (source instanceof LocalDateTime) {
            return (LocalDateTime) source;
        }
        // 3. ZonedDateTime → LocalDateTime
        if (source instanceof ZonedDateTime) {
            return ((ZonedDateTime) source).toLocalDateTime();
        }
        // 4. OffsetDateTime → ZonedDateTime → LocalDateTime
        if (source instanceof OffsetDateTime) {
            return ((OffsetDateTime) source).toZonedDateTime().toLocalDateTime();
        }
        // 5. Instant → UTC LocalDateTime
        if (source instanceof Instant) {
            return LocalDateTime.ofInstant((Instant) source, ZoneOffset.UTC);
        }
        // 6. java.util.Date (covers java.sql.Timestamp) → UTC LocalDateTime
        if (source instanceof Date) {
            Instant instant = ((Date) source).toInstant();
            return LocalDateTime.ofInstant(instant, ZoneOffset.UTC);
        }
        // 7. Calendar → respect the calendar’s time‑zone
        if (source instanceof Calendar) {
            Calendar cal = (Calendar) source;
            Instant instant = cal.toInstant();
            ZoneId zone = cal.getTimeZone().toZoneId();
            return LocalDateTime.ofInstant(instant, zone);
        }
        // 8. LocalDate → start of day
        if (source instanceof LocalDate) {
            return ((LocalDate) source).atStartOfDay();
        }
        // 9. String → ISO_LOCAL_DATE_TIME parsing
        if (source instanceof String) {
            // Let the parser throw DateTimeParseException on malformed input.
            return LocalDateTime.parse((String) source, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        }
        // 10. Long (epoch‑millis) – only accept “realistic” epoch values.
        if (source instanceof Long) {
            long epochMilli = (Long) source;
            if (epochMilli >= MIN_EPOCH_MILLIS_FOR_LONG) {
                Instant instant = Instant.ofEpochMilli(epochMilli);
                return LocalDateTime.ofInstant(instant, ZoneOffset.UTC);
            }
            throw new IllegalArgumentException("Unsupported epoch‑millis value: " + epochMilli);
        }
        // 11. Fallback – try the supplied Converter if it is present.
        if (converter != null) {
            Object result = converter.convert(source, LocalDateTime.class);
            if (result instanceof LocalDateTime) {
                return (LocalDateTime) result;
            }
        }
        // 12. No conversion path found.
        throw new IllegalArgumentException("Cannot convert type [" + source.getClass().getName() + "] to LocalDateTime");
    }
}
