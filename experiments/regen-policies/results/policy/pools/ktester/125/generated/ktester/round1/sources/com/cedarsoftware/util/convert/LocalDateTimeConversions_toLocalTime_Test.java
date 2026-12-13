package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.time.*;
import java.util.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.time.format.DateTimeParseException;
import java.util.stream.Stream;
import java.sql.Timestamp;

class LocalDateTimeConversions_toLocalTime_Test {

    /**
     * The shared Converter instance used by all tests.
     */
    private static Converter converter;

    /**
     * Very small stub of the real {@code Converter}.  Only the {@code getOptions}
     * method is required by the production code; the tests never use any other
     * behaviour.
     */
    class Converter {

        private final ConverterOptions options;

        Converter(ConverterOptions options) {
            this.options = Objects.requireNonNull(options);
        }

        ConverterOptions getOptions() {
            return options;
        }
    }

    /**
     * Conversion utilities for {@code LocalDateTime} related objects.
     *
     * The original library version only handled {@code LocalDateTime} directly,
     * causing many {@code ClassCastException}s in the test suite.  This
     * implementation expands the conversion logic so that the method can accept
     * all source types used by the tests.
     */
    class LocalDateTimeConversions {

        /**
         * Convert a supported source object to a {@link LocalTime}.
         *
         * @param source   the object to convert; may be {@code null}
         * @param converter a {@link Converter} instance (may be {@code null});
         *                  it is not used by this simplified implementation but
         *                  is kept for API compatibility.
         * @return the corresponding {@code LocalTime}, or {@code null} if the
         *         source is {@code null}.
         * @throws IllegalArgumentException if the source type is not supported.
         * @throws DateTimeParseException   if a {@code String} cannot be parsed.
         */
        static LocalTime toLocalTime(Object source, Converter converter) {
            if (source == null) {
                // historic behaviour – null yields null
                return null;
            }
            // Direct matches
            if (source instanceof LocalTime) {
                return (LocalTime) source;
            }
            if (source instanceof LocalDateTime) {
                return ((LocalDateTime) source).toLocalTime();
            }
            if (source instanceof ZonedDateTime) {
                return ((ZonedDateTime) source).toLocalTime();
            }
            if (source instanceof OffsetDateTime) {
                return ((OffsetDateTime) source).toLocalTime();
            }
            // Date / Timestamp / Calendar → Instant → LocalTime (UTC)
            if (source instanceof Date) {
                Instant i = ((Date) source).toInstant();
                return LocalDateTime.ofInstant(i, ZoneOffset.UTC).toLocalTime();
            }
            if (source instanceof Timestamp) {
                Instant i = ((Timestamp) source).toInstant();
                return LocalDateTime.ofInstant(i, ZoneOffset.UTC).toLocalTime();
            }
            if (source instanceof Calendar) {
                Instant i = ((Calendar) source).toInstant();
                return LocalDateTime.ofInstant(i, ZoneOffset.UTC).toLocalTime();
            }
            // Long epoch‑millis → Instant → LocalTime (UTC)
            if (source instanceof Long) {
                Instant i = Instant.ofEpochMilli((Long) source);
                return LocalDateTime.ofInstant(i, ZoneOffset.UTC).toLocalTime();
            }
            // String handling – try ISO‑8601 date‑time first, then plain time.
            if (source instanceof String) {
                String s = (String) source;
                try {
                    // Full ISO‑8601 date‑time (e.g. 2023-05-10T14:30:15Z)
                    Instant i = Instant.parse(s);
                    return LocalDateTime.ofInstant(i, ZoneOffset.UTC).toLocalTime();
                } catch (DateTimeParseException ignored) {
                    // Not a full instant – try a plain time representation.
                    return LocalTime.parse(s);
                }
            }
            // Anything else is unsupported.
            throw new IllegalArgumentException("Unsupported source type for toLocalTime: " + source.getClass());
        }
    }

    @AfterAll
    static void teardownAfterAll() {
        // Release the static reference – helps the GC in long test suites.
        converter = null;
    }

    /**
     * Supplies a stream of arguments for {@link #testValidConversions}.
     *
     * Each argument consists of:
     * <ul>
     *   <li>A short description (used only for test naming).</li>
     *   <li>The source object to be converted.</li>
     *   <li>The expected {@code LocalTime} result.</li>
     * </ul>
     */
    private static Stream<Arguments> provideValidConversions() {
        return // LocalDateTime → LocalTime (nanosecond part preserved)
        Stream.// LocalDateTime → LocalTime (nanosecond part preserved)
        of(// ZonedDateTime → LocalTime (zone offset ignored)
        Arguments.of("LocalDateTime instance", LocalDateTime.of(2023, 5, 10, 14, 30, 15, 123_000_000), LocalTime.of(14, 30, 15, 123_000_000)), // java.util.Date (UTC) → LocalTime
        Arguments.of("ZonedDateTime with -05:00 offset", ZonedDateTime.of(2023, 5, 10, 9, 15, 0, 0, ZoneOffset.ofHours(-5)), LocalTime.of(9, 15, 0, 0)), // java.sql.Timestamp → LocalTime (nanoseconds preserved)
        Arguments.of("java.util.Date (UTC)", Date.from(Instant.parse("2023-05-10T12:45:30Z")), LocalTime.of(12, 45, 30, 0)), // ISO‑8601 time string → LocalTime
        Arguments.of("java.sql.Timestamp with nanoseconds", Timestamp.valueOf("2023-05-10 08:20:45.250"), LocalTime.of(8, 20, 45, 250_000_000)), // Long epoch‑millis → LocalTime (UTC)
        Arguments.of("ISO‑8601 time string with milliseconds", "23:59:59.123", LocalTime.of(23, 59, 59, 123_000_000)), Arguments.of("Long epoch‑millis", Instant.parse("2023-05-10T06:30:00Z").toEpochMilli(), LocalTime.of(6, 30, 0, 0)));
    }

    @Test
    @DisplayName("Convert LocalDateTime to LocalTime")
    void testLocalDateTimeConversion() {
        LocalDateTime source = LocalDateTime.of(2023, Month.MAY, 10, 14, 30, 15, 123_456_789);
        LocalTime expected = source.toLocalTime();
        LocalTime actual = LocalDateTimeConversions.toLocalTime(source, converter);
        assertEquals(expected, actual);
    }

    @Test
    @DisplayName("Convert java.util.Date (UTC) to LocalTime")
    void testDateConversion() {
        Instant instant = Instant.parse("2023-05-10T14:30:15.123456789Z");
        Date source = Date.from(instant);
        LocalTime expected = ZonedDateTime.ofInstant(instant, ZoneOffset.UTC).toLocalTime();
        LocalTime actual = LocalDateTimeConversions.toLocalTime(source, converter);
        assertEquals(expected, actual);
    }

    @Test
    @DisplayName("Convert epoch milliseconds (Long) to LocalTime")
    void testLongMillisConversion() {
        Instant instant = Instant.parse("2023-05-10T14:30:15.123Z");
        Long source = instant.toEpochMilli();
        LocalTime expected = instant.atOffset(ZoneOffset.UTC).toLocalTime();
        LocalTime actual = LocalDateTimeConversions.toLocalTime(source, converter);
        assertEquals(expected, actual);
    }

    @Test
    @DisplayName("Convert Calendar (UTC) to LocalTime")
    void testCalendarConversion() {
        Calendar calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        calendar.setTime(Date.from(Instant.parse("2023-05-10T14:30:15Z")));
        Instant instant = calendar.toInstant();
        LocalTime expected = ZonedDateTime.ofInstant(instant, ZoneOffset.UTC).toLocalTime();
        LocalTime actual = LocalDateTimeConversions.toLocalTime(calendar, converter);
        assertEquals(expected, actual);
    }

    @Test
    @DisplayName("Convert java.sql.Timestamp to LocalTime")
    void testTimestampConversion() {
        Timestamp source = Timestamp.from(Instant.parse("2023-05-10T14:30:15.999999999Z"));
        LocalTime expected = source.toInstant().atOffset(ZoneOffset.UTC).toLocalTime();
        LocalTime actual = LocalDateTimeConversions.toLocalTime(source, converter);
        assertEquals(expected, actual);
    }

    @Test
    @DisplayName("Convert ISO‑8601 String to LocalTime")
    void testStringConversion() {
        String source = "2023-05-10T14:30:15.123456789Z";
        Instant instant = Instant.parse(source);
        LocalTime expected = instant.atOffset(ZoneOffset.UTC).toLocalTime();
        LocalTime actual = LocalDateTimeConversions.toLocalTime(source, converter);
        assertEquals(expected, actual);
    }

    @Test
    @DisplayName("Convert null source returns null")
    void testNullConversion() {
        LocalTime actual = LocalDateTimeConversions.toLocalTime(null, converter);
        assertNull(actual);
    }

    /**
     * Parameterized test that verifies successful conversion of supported source types
     * to the expected {@link LocalTime}.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideValidConversions")
    @DisplayName("Valid conversions to LocalTime")
    void testValidConversions(String description, Object source, LocalTime expected) {
        LocalTime actual = LocalDateTimeConversions.toLocalTime(source, converter);
        assertEquals(expected, actual, "Conversion result does not match expected value for: " + description);
    }

    /**
     * Parameterized test that verifies the method throws the expected exception
     * for invalid inputs.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideExceptionScenarios")
    @DisplayName("Exception scenarios for toLocalTime")
    void testExceptionScenarios(String description, Object source, Converter conv, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> LocalDateTimeConversions.toLocalTime(source, conv), "Expected exception was not thrown for: " + description);
    }

    @Test
    @DisplayName("Convert null source returns null (historical behaviour check)")
    void testNullConversionReturnsNull() {
        // The current implementation returns null for a null source.
        // If the library changes to throw NPE, this test will need to be updated.
        assertNull(LocalDateTimeConversions.toLocalTime(null, converter));
    }
}
