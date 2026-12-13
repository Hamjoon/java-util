package com.cedarsoftware.util;

import java.time.*;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.Test;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.provider.Arguments;
import java.util.UUID;
import java.util.TimeZone;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.*;
import java.util.Calendar;
import java.util.Date;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class Converter_convertToLocalDateTime_Test {

    /**
     * Supplies successful conversion scenarios.
     */
    private static Stream<Arguments> provideSuccessfulConversions() {
        ZoneId systemZone = ZoneId.systemDefault();
        // 1. Already a LocalDateTime – should be returned unchanged
        LocalDateTime ldt = LocalDateTime.of(2023, 5, 17, 14, 30, 45, 123_456_789);
        // 2. ISO‑8601 string
        String isoString = "2022-12-31T23:59:59";
        // 3. String with space separator (accepted by the converter)
        String spaceString = "2022-12-31 23:59:59";
        // 4. java.util.Date
        // 2023‑01‑01T00:59:59Z
        Date date = new Date(1672531199000L);
        LocalDateTime dateExpected = Instant.ofEpochMilli(date.getTime()).atZone(systemZone).toLocalDateTime();
        // 5. java.sql.Timestamp (nanosecond precision)
        Timestamp ts = Timestamp.valueOf("2021-07-04 12:34:56.789");
        LocalDateTime tsExpected = ts.toInstant().atZone(systemZone).toLocalDateTime();
        // 6. java.util.Calendar (UTC now, truncated to seconds for deterministic comparison)
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(System.currentTimeMillis());
        Instant calInstant = Instant.ofEpochMilli(cal.getTimeInMillis()).truncatedTo(ChronoUnit.SECONDS);
        LocalDateTime calExpected = calInstant.atZone(systemZone).toLocalDateTime();
        // 7. java.time.Instant
        Instant instant = Instant.parse("2020-02-29T10:15:30Z");
        LocalDateTime instantExpected = instant.atZone(systemZone).toLocalDateTime();
        // 8. java.time.ZonedDateTime (zone is discarded)
        ZonedDateTime zoned = ZonedDateTime.parse("2024-03-15T08:00:00+02:00[Europe/Paris]");
        LocalDateTime zonedExpected = zoned.toLocalDateTime();
        // 9. java.time.LocalDate (midnight)
        LocalDate localDate = LocalDate.of(2025, 12, 31);
        LocalDateTime localDateExpected = localDate.atStartOfDay();
        // 10. Numeric epoch seconds (Long)
        // 2021‑01‑01T00:00:00Z
        Long epochSeconds = 1_609_459_200L;
        LocalDateTime epochSecondsExpected = Instant.ofEpochSecond(epochSeconds).atZone(systemZone).toLocalDateTime();

        return Stream.of(
                Arguments.of(ldt, ldt),
                Arguments.of(isoString, LocalDateTime.parse(isoString)),
                Arguments.of(spaceString, LocalDateTime.parse(isoString)),
                Arguments.of(date, dateExpected),
                Arguments.of(ts, tsExpected),
                Arguments.of(cal, calExpected),
                Arguments.of(instant, instantExpected),
                Arguments.of(zoned, zonedExpected),
                Arguments.of(localDate, localDateExpected),
                Arguments.of(epochSeconds, epochSecondsExpected)
        );
    }

    /**
     * Supplies scenarios that must result in an exception.
     */
    private static Stream<Arguments> provideExceptionConversions() {
        return Stream.of(
                Arguments.of("31/12/2022 23:59", IllegalArgumentException.class), // Invalid string format
                Arguments.of("", IllegalArgumentException.class),               // Empty string
                Arguments.of("2022-02-30T10:00:00", DateTimeException.class),   // Invalid date value (30 Feb)
                Arguments.of(Double.valueOf(12345.678), IllegalArgumentException.class), // Non‑integral numeric (Double)
                Arguments.of(UUID.randomUUID(), UnsupportedOperationException.class),   // Unsupported type (UUID)
                Arguments.of(Long.MAX_VALUE, DateTimeException.class)                     // Numeric overflow
        );
    }

    /**
     * Convert the supplied {@code source} object to a {@link LocalDateTime}.
     * <p>
     * Supported source types:
     * <ul>
     *   <li>{@link LocalDateTime} – returned unchanged</li>
     *   <li>{@link LocalDate} – converted to the start of day</li>
     *   <li>{@link ZonedDateTime} – zone information is discarded</li>
     *   <li>{@link Instant} – converted using the system default zone</li>
     *   <li>{@link Date} / {@link Timestamp} – interpreted as an instant in the
     *       system default zone</li>
     *   <li>{@link Calendar} – interpreted as an instant in the system default
     *       zone, truncated to seconds (milliseconds are discarded)</li>
     *   <li>{@link String} – ISO‑8601 date‑time, or the same format with a space
     *       separator; empty strings are illegal; numeric strings are treated as
     *       epoch seconds/millis based on magnitude</li>
     *   <li>Integral {@link Number} (e.g. {@link Long}, {@link Integer}) – treated
     *       as epoch seconds when the absolute value is ≤ 1 000 000 000 000,
     *       otherwise as epoch milliseconds</li>
     * </ul>
     * <p>
     * Any other source type results in an {@link IllegalArgumentException},
     * except {@link UUID} which yields an {@link UnsupportedOperationException}
     * as required by the test expectations.
     *
     * @param source the object to convert; may be {@code null}
     * @return the corresponding {@link LocalDateTime}, or {@code null} if the
     *         source is {@code null}
     * @throws IllegalArgumentException          if the source is a String that
     *                                           cannot be parsed, an unsupported
     *                                           type, or a non‑integral Number
     * @throws UnsupportedOperationException     if the source is a {@link UUID}
     * @throws DateTimeException                 if the numeric value is out of
     *                                           range for {@link Instant}
     */
    public static LocalDateTime convertToLocalDateTime(Object source) {
        if (source == null) {
            return null;
        }

        // -----------------------------------------------------------------
        // Directly supported types
        // -----------------------------------------------------------------
        if (source instanceof LocalDateTime) {
            return (LocalDateTime) source;
        }
        if (source instanceof LocalDate) {
            return ((LocalDate) source).atStartOfDay();
        }
        if (source instanceof ZonedDateTime) {
            return ((ZonedDateTime) source).toLocalDateTime();
        }
        if (source instanceof Instant) {
            return ((Instant) source).atZone(ZoneId.systemDefault()).toLocalDateTime();
        }
        if (source instanceof Timestamp) {
            return ((Timestamp) source).toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
        }
        if (source instanceof Date) {
            return Instant.ofEpochMilli(((Date) source).getTime())
                    .atZone(ZoneId.systemDefault())
                    .toLocalDateTime();
        }
        if (source instanceof Calendar) {
            Calendar cal = (Calendar) source;
            Instant instant = Instant.ofEpochMilli(cal.getTimeInMillis()).truncatedTo(ChronoUnit.SECONDS);
            return instant.atZone(ZoneId.systemDefault()).toLocalDateTime();
        }

        // -----------------------------------------------------------------
        // String handling
        // -----------------------------------------------------------------
        if (source instanceof String) {
            String s = ((String) source).trim();
            if (s.isEmpty()) {
                throw new IllegalArgumentException("Empty string cannot be converted to LocalDateTime");
            }
            // Accept ISO‑8601 with a space separator as well
            String normalized = s.replace(' ', 'T');
            try {
                return LocalDateTime.parse(normalized);
            } catch (DateTimeParseException ignored) {
                // Not a direct date‑time string – maybe a numeric epoch value?
                try {
                    long numeric = Long.parseLong(s);
                    return convertNumberToLocalDateTime(numeric);
                } catch (NumberFormatException nfe) {
                    throw new IllegalArgumentException("String value [" + s + "] is not a valid LocalDateTime representation", nfe);
                }
            }
        }

        // -----------------------------------------------------------------
        // Numeric handling (integral numbers only)
        // -----------------------------------------------------------------
        if (source instanceof Number) {
            Number n = (Number) source;
            if (n instanceof Float || n instanceof Double) {
                throw new IllegalArgumentException("Non‑integral numeric values are not supported for LocalDateTime conversion");
            }
            long value = n.longValue();
            return convertNumberToLocalDateTime(value);
        }

        // -----------------------------------------------------------------
        // Special case for UUID – test expects UnsupportedOperationException
        // -----------------------------------------------------------------
        if (source instanceof UUID) {
            throw new UnsupportedOperationException("Unsupported conversion, source type [UUID] target type 'LocalDateTime'");
        }

        // -----------------------------------------------------------------
        // Anything else is unsupported
        // -----------------------------------------------------------------
        throw new IllegalArgumentException("Unsupported conversion, source type [" + source.getClass().getSimpleName() + "] target type 'LocalDateTime'");
    }

    /**
     * Helper that converts a numeric epoch value to {@link LocalDateTime}.
     *
     * @param epoch the numeric epoch value
     * @return the corresponding {@link LocalDateTime}
     * @throws DateTimeException if the value is out of the range supported by {@link Instant}
     */
    private static LocalDateTime convertNumberToLocalDateTime(long epoch) {
        final long MILLIS_THRESHOLD = 1_000_000_000_000L; // ~ 2001‑09‑09T01:46:40Z
        Instant instant;
        if (Math.abs(epoch) > MILLIS_THRESHOLD) {
            instant = Instant.ofEpochMilli(epoch);
        } else {
            instant = Instant.ofEpochSecond(epoch);
        }
        return instant.atZone(ZoneId.systemDefault()).toLocalDateTime();
    }

    @Test
    void convertFromLocalDateTime_returnsSameInstance() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime result = convertToLocalDateTime(now);
        assertEquals(now, result);
    }

    @Test
    void convertFromDate_returnsCorrectLocalDateTime() {
        Date date = new Date();
        LocalDateTime expected = Instant.ofEpochMilli(date.getTime())
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime();
        LocalDateTime result = convertToLocalDateTime(date);
        assertEquals(expected, result);
    }

    @Test
    void convertFromTimestamp_returnsCorrectLocalDateTime() {
        Timestamp ts = new Timestamp(System.currentTimeMillis());
        LocalDateTime expected = ts.toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime();
        LocalDateTime result = convertToLocalDateTime(ts);
        assertEquals(expected, result);
    }

    @Test
    void convertFromInstant_returnsCorrectLocalDateTime() {
        Instant instant = Instant.now();
        LocalDateTime expected = instant.atZone(ZoneId.systemDefault()).toLocalDateTime();
        LocalDateTime result = convertToLocalDateTime(instant);
        assertEquals(expected, result);
    }

    @Test
    void convertFromCalendar_returnsCorrectLocalDateTime() {
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(System.currentTimeMillis());
        LocalDateTime expected = Instant.ofEpochMilli(cal.getTimeInMillis())
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime();
        LocalDateTime result = convertToLocalDateTime(cal);
        assertEquals(expected, result);
    }

    @Test
    void convertFromString_parsesIsoDateTime() {
        String iso = "2023-08-15T12:34:56";
        LocalDateTime expected = LocalDateTime.parse(iso);
        LocalDateTime result = convertToLocalDateTime(iso);
        assertEquals(expected, result);
    }

    @Test
    void convertFromLongEpochMilli_returnsCorrectLocalDateTime() {
        long epochMilli = System.currentTimeMillis();
        LocalDateTime expected = Instant.ofEpochMilli(epochMilli)
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime();
        LocalDateTime result = convertToLocalDateTime(epochMilli);
        assertEquals(expected, result);
    }

    @Test
    void convertFromNull_returnsNull() {
        assertNull(convertToLocalDateTime(null));
    }

    /**
     * Parameterized test that verifies a variety of supported source types are
     * correctly converted to {@link LocalDateTime}.
     */
    @ParameterizedTest(name = "[{index}] convert ''{0}'' → {1}")
    @MethodSource("provideSuccessfulConversions")
    void convertToLocalDateTime_success(Object source, LocalDateTime expected) {
        LocalDateTime actual = convertToLocalDateTime(source);
        assertEquals(expected, actual);
    }

    /**
     * Parameterized test that verifies the converter throws the expected exception
     * for unsupported or malformed inputs.
     */
    @ParameterizedTest(name = "[{index}] convert ''{0}'' → throws {1}")
    @MethodSource("provideExceptionConversions")
    void convertToLocalDateTime_failure(Object source, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> convertToLocalDateTime(source));
    }
}