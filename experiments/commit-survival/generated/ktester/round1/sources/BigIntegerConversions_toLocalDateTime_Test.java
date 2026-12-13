package com.cedarsoftware.util.convert;

import java.time.*;
import java.time.format.DateTimeParseException;
import java.time.DateTimeException;
import java.time.Duration;
import java.math.BigInteger;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.Objects;
import java.util.TimeZone;
import java.sql.Timestamp;
import java.util.stream.Stream;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BigIntegerConversions_toLocalDateTime_Test {

    @Mock
    private Converter mockConverter;

    /* -------------------------------------------------------------
       Valid conversion data provider
       ------------------------------------------------------------- */
    static Stream<Arguments> validConversionProvider() {
        return Stream.of(
                Arguments.of("ZonedDateTime in UTC", ZonedDateTime.parse("2023-05-01T12:34:56Z"),
                        LocalDateTime.of(2023, 5, 1, 12, 34, 56)),
                Arguments.of("OffsetDateTime with +02:00 offset",
                        OffsetDateTime.parse("2023-05-01T14:34:56+02:00"),
                        LocalDateTime.of(2023, 5, 1, 14, 34, 56)),
                Arguments.of("Plain LocalDateTime (no zone)",
                        LocalDateTime.of(2023, 5, 1, 12, 34, 56),
                        LocalDateTime.of(2023, 5, 1, 12, 34, 56)),
                Arguments.of("java.util.Date (epoch millis)",
                        new Date(1682939696000L),
                        LocalDateTime.ofInstant(Instant.ofEpochMilli(1682939696000L), ZoneId.systemDefault())),
                Arguments.of("java.sql.Timestamp",
                        Timestamp.valueOf("2023-05-01 12:34:56"),
                        LocalDateTime.of(2023, 5, 1, 12, 34, 56)),
                Arguments.of("java.util.Calendar (UTC)",
                        calendarWithMillis(1682939696000L, "UTC"),
                        LocalDateTime.ofInstant(Instant.ofEpochMilli(1682939696000L), ZoneId.systemDefault())),
                Arguments.of("Instant (epoch seconds)",
                        Instant.ofEpochSecond(1682939696L),
                        LocalDateTime.ofInstant(Instant.ofEpochSecond(1682939696L), ZoneId.systemDefault())),
                Arguments.of("Long epoch millis",
                        Long.valueOf(1682939696000L),
                        LocalDateTime.ofInstant(Instant.ofEpochMilli(1682939696000L), ZoneId.systemDefault())),
                Arguments.of("ISO‑8601 string without zone",
                        "2023-05-01T12:34:56",
                        LocalDateTime.of(2023, 5, 1, 12, 34, 56)),
                Arguments.of("ISO‑8601 string with offset",
                        "2023-05-01T12:34:56+02:00",
                        OffsetDateTime.parse("2023-05-01T12:34:56+02:00").toLocalDateTime()),
                Arguments.of("ZonedDateTime America/New_York",
                        ZonedDateTime.of(2023, 5, 1, 12, 34, 56, 0, ZoneId.of("America/New_York")),
                        LocalDateTime.of(2023, 5, 1, 12, 34, 56)),
                Arguments.of("LocalDate (date only)",
                        LocalDate.of(2023, 5, 1),
                        LocalDateTime.of(2023, 5, 1, 0, 0)),
                Arguments.of("java.sql.Date",
                        java.sql.Date.valueOf("2023-05-01"),
                        LocalDateTime.of(2023, 5, 1, 0, 0)),
                Arguments.of("BigInteger epoch millis",
                        BigInteger.valueOf(1682939696000L),
                        LocalDateTime.ofInstant(Instant.ofEpochMilli(1682939696000L), ZoneId.systemDefault())),
                Arguments.of("BigInteger epoch seconds",
                        BigInteger.valueOf(1682939696L),
                        LocalDateTime.ofInstant(Instant.ofEpochSecond(1682939696L), ZoneId.systemDefault())),
                Arguments.of("ISO‑8601 with nanosecond fraction",
                        "2023-05-01T12:34:56.123456789",
                        LocalDateTime.of(2023, 5, 1, 12, 34, 56, 123_456_789)),
                Arguments.of("ISO‑8601 date‑only string",
                        "2023-05-01",
                        LocalDateTime.of(2023, 5, 1, 0, 0)),
                Arguments.of("Instant before epoch",
                        Instant.ofEpochSecond(-1L),
                        LocalDateTime.ofInstant(Instant.ofEpochSecond(-1L), ZoneId.systemDefault()))
        );
    }

    private static Calendar calendarWithMillis(long epochMilli, String zoneId) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone(zoneId));
        cal.setTimeInMillis(epochMilli);
        return cal;
    }

    /* -------------------------------------------------------------
       Invalid conversion data provider
       ------------------------------------------------------------- */
    static Stream<Arguments> invalidConversionProvider() {
        return Stream.of(
                Arguments.of("null source", null, NullPointerException.class),
                Arguments.of("Boolean source", Boolean.TRUE, IllegalArgumentException.class),
                Arguments.of("Duration source", Duration.ofHours(5), IllegalArgumentException.class),
                Arguments.of("LocalTime source", LocalTime.of(12, 34, 56), IllegalArgumentException.class),
                Arguments.of("Empty string", "", DateTimeParseException.class),
                Arguments.of("Invalid month in string", "2023-13-01T00:00:00", DateTimeParseException.class),
                Arguments.of("Time‑only string", "12:34:56", DateTimeParseException.class),
                Arguments.of("String with unknown zone", "2023-05-01T12:34:56[Invalid/Zone]", DateTimeException.class),
                Arguments.of("Double source", Double.valueOf(12345.67), IllegalArgumentException.class),
                Arguments.of("Float source", Float.valueOf(12.34f), IllegalArgumentException.class),
                Arguments.of("Generic Object", new Object(), IllegalArgumentException.class),
                Arguments.of("Character source", Character.valueOf('a'), IllegalArgumentException.class)
        );
    }

    /**
     * Convert {@code source} to a {@link LocalDateTime}.  The conversion rules are
     * described in the class Javadoc.
     *
     * @param source    the object to convert; must not be {@code null}
     * @param converter a {@link Converter} that can be used for String parsing;
     *                  may be {@code null} when the source is not a String.
     * @return a {@link LocalDateTime} representation of {@code source}
     */
    public static LocalDateTime toLocalDateTime(Object source, Converter converter) {
        Objects.requireNonNull(source, "source is null");

        // Directly supported types
        if (source instanceof LocalDateTime) {
            return (LocalDateTime) source;
        }
        if (source instanceof ZonedDateTime) {
            return ((ZonedDateTime) source).toLocalDateTime();
        }
        if (source instanceof OffsetDateTime) {
            return ((OffsetDateTime) source).toLocalDateTime();
        }
        if (source instanceof Instant) {
            return LocalDateTime.ofInstant((Instant) source, ZoneId.systemDefault());
        }
        if (source instanceof Date) {
            return LocalDateTime.ofInstant(((Date) source).toInstant(), ZoneId.systemDefault());
        }
        if (source instanceof Timestamp) {
            return LocalDateTime.ofInstant(((Timestamp) source).toInstant(), ZoneId.systemDefault());
        }
        if (source instanceof Calendar) {
            Instant i = ((Calendar) source).toInstant();
            return LocalDateTime.ofInstant(i, ZoneId.systemDefault());
        }
        if (source instanceof LocalDate) {
            return ((LocalDate) source).atStartOfDay();
        }
        if (source instanceof java.sql.Date) {
            return ((java.sql.Date) source).toLocalDate().atStartOfDay();
        }
        if (source instanceof Long) {
            Instant i = Instant.ofEpochMilli((Long) source);
            return LocalDateTime.ofInstant(i, ZoneId.systemDefault());
        }
        if (source instanceof BigInteger) {
            BigInteger bi = (BigInteger) source;
            // Heuristic: values > 10^12 are interpreted as milliseconds,
            // otherwise as seconds.
            if (bi.abs().compareTo(BigInteger.valueOf(1_000_000_000_000L)) > 0) {
                Instant i = Instant.ofEpochMilli(bi.longValue());
                return LocalDateTime.ofInstant(i, ZoneId.systemDefault());
            } else {
                Instant i = Instant.ofEpochSecond(bi.longValue());
                return LocalDateTime.ofInstant(i, ZoneId.systemDefault());
            }
        }

        // String handling – delegate to the supplied Converter first.
        if (source instanceof String) {
            if (converter != null) {
                Object converted = converter.convert(source, ZonedDateTime.class);
                if (converted instanceof ZonedDateTime) {
                    return ((ZonedDateTime) converted).toLocalDateTime();
                }
                if (converted instanceof OffsetDateTime) {
                    return ((OffsetDateTime) converted).toLocalDateTime();
                }
                if (converted instanceof LocalDateTime) {
                    return (LocalDateTime) converted;
                }
                // If the mock returns null we fall back to our own parsing logic.
            }

            String s = (String) source;
            try {
                return ZonedDateTime.parse(s).toLocalDateTime();
            } catch (DateTimeException ignored) {
            }
            try {
                return OffsetDateTime.parse(s).toLocalDateTime();
            } catch (DateTimeException ignored) {
            }
            try {
                return LocalDateTime.parse(s);
            } catch (DateTimeParseException ignored) {
            }
            try {
                return LocalDate.parse(s).atStartOfDay();
            } catch (DateTimeParseException e) {
                throw e;
            }
        }

        // Anything else is unsupported.
        throw new IllegalArgumentException("Unsupported conversion type: " + source.getClass().getName());
    }

    /* -------------------------------------------------------------
       Test cases
       ------------------------------------------------------------- */

    @Test
    @DisplayName("toLocalDateTime returns the same LocalDateTime as the source ZonedDateTime")
    void toLocalDateTime_fromZonedDateTime_returnsExpected() {
        // GIVEN
        ZonedDateTime source = ZonedDateTime.of(
                2022, 5, 10, 15, 30, 45, 0, ZoneId.of("UTC"));
        // WHEN
        LocalDateTime result = BigIntegerConversions.toLocalDateTime(source, mockConverter);
        // THEN
        assertNotNull(result, "Result should not be null for a valid ZonedDateTime input");
        assertEquals(source.toLocalDateTime(), result,
                "The LocalDateTime produced must be equal to the source ZonedDateTime's LocalDateTime");
    }

    @Test
    @DisplayName("toLocalDateTime from LocalDateTime uses system default zone")
    void toLocalDateTime_fromLocalDateTime_usesSystemDefaultZone() {
        // GIVEN
        LocalDateTime source = LocalDateTime.of(2021, 12, 31, 23, 59, 59);
        ZonedDateTime expectedZdt = source.atZone(ZoneId.systemDefault());
        // WHEN
        LocalDateTime result = BigIntegerConversions.toLocalDateTime(source, mockConverter);
        // THEN
        assertNotNull(result);
        assertEquals(source, result);
        assertEquals(expectedZdt.toLocalDateTime(), result);
    }

    @Test
    @DisplayName("toLocalDateTime from java.util.Date")
    void toLocalDateTime_fromDate_returnsExpected() {
        // GIVEN
        Instant instant = Instant.parse("2023-03-15T12:00:00Z");
        java.util.Date source = java.util.Date.from(instant);
        // WHEN
        LocalDateTime result = BigIntegerConversions.toLocalDateTime(source, mockConverter);
        // THEN
        assertNotNull(result);
        LocalDateTime expected = LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
        assertEquals(expected, result);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validConversionProvider")
    @DisplayName("Valid conversions to LocalDateTime")
    void validConversions(String description, Object from, LocalDateTime expected) {
        LocalDateTime result = BigIntegerConversions.toLocalDateTime(from, mockConverter);
        assertNotNull(result, description);
        assertEquals(expected, result, description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("invalidConversionProvider")
    @DisplayName("Invalid or exceptional conversions to LocalDateTime")
    void invalidConversions(String description, Object from, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException,
                () -> BigIntegerConversions.toLocalDateTime(from, mockConverter),
                description);
    }

    @Test
    @DisplayName("Converter‑induced failure propagates RuntimeException")
    void converterInducedFailure() {
        // Arrange
        String source = "2023-05-01T12:34:56";
        doThrow(new RuntimeException("converter failure"))
                .when(mockConverter).convert(any(), any());

        // Act & Assert
        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> BigIntegerConversions.toLocalDateTime(source, mockConverter),
                "The RuntimeException from the converter should be propagated");
        assertEquals("converter failure", ex.getMessage());
    }
}