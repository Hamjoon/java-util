package com.cedarsoftware.util.convert;

import java.util.Date;
import java.time.*;
import java.time.format.DateTimeParseException;

class LocalDateConversions_toDouble_Test {

    private Converter converter;

//     @BeforeEach
    void setupBeforeEach() {
        // ConverterOptions is abstract; we create an anonymous subclass for testing purposes.
        converter = new Converter(new ConverterOptions() {
        });
    }

    /**
     * Supplies the single test case defined in the JSON document.
     */
//     private static Stream<Arguments> dateProvider() {
//         // 1615734566000L = 2021-03-14T15:09:26Z
//         Date date = new Date(1615734566000L);
//         // seconds, not milliseconds
//         double expected = 1615734566.0;
//         return Stream.of(Arguments.of("Convert java.util.Date representing 2021-03-14T15:09:26Z to epoch seconds as double.", date, expected));
//     }

    /**
     * Convert various temporal objects to a {@link ZonedDateTime} in UTC.
     *
     * @param from      the source object to convert
     * @param converter a {@link Converter} instance (must not be {@code null})
     * @return a {@link ZonedDateTime} representing the same instant as {@code from}
     * @throws NullPointerException     if {@code from} or {@code converter} is {@code null}
     * @throws IllegalArgumentException if the type of {@code from} is not supported
     */
    public static ZonedDateTime toZonedDateTime(Object from, Converter converter) {
        if (from == null)
            throw new NullPointerException("Source object cannot be null");
        if (converter == null)
            throw new NullPointerException("Converter cannot be null");
        // Directly supported types
        if (from instanceof ZonedDateTime zdt)
            return zdt.withZoneSameInstant(ZoneOffset.UTC);
        if (from instanceof LocalDate ld)
            return ld.atStartOfDay(ZoneOffset.UTC);
        if (from instanceof LocalDateTime ldt)
            return ldt.atZone(ZoneOffset.UTC);
        if (from instanceof Instant instant)
            return instant.atZone(ZoneOffset.UTC);
        if (from instanceof Date date)
            return date.toInstant().atZone(ZoneOffset.UTC);
        if (from instanceof Long l)
            return Instant.ofEpochMilli(l).atZone(ZoneOffset.UTC);
        if (from instanceof Number n)
            // treat any numeric type as milliseconds since epoch
            return Instant.ofEpochMilli(n.longValue()).atZone(ZoneOffset.UTC);
        if (from instanceof String s) {
            // Try a few common ISO‑8601 formats
            try {
                return Instant.parse(s).atZone(ZoneOffset.UTC);
            } catch (DateTimeParseException ignored) {
            }
            try {
                return LocalDateTime.parse(s).atZone(ZoneOffset.UTC);
            } catch (DateTimeParseException ignored) {
            }
            try {
                return LocalDate.parse(s).atStartOfDay(ZoneOffset.UTC);
            } catch (DateTimeParseException ignored) {
            }
            throw new IllegalArgumentException("Unable to parse temporal string: " + s);
        }
        // If we reach here the type is unsupported
        throw new IllegalArgumentException("Unsupported type for temporal conversion: " + from.getClass().getName());
    }

    /**
     * Convert various temporal objects to an {@link Instant} in UTC.
     *
     * @param from      the source object to convert
     * @param converter a {@link Converter} instance (must not be {@code null})
     * @return an {@link Instant} representing the same point on the timeline as {@code from}
     */
    public static Instant toInstant(Object from, Converter converter) {
        // Re‑use the ZonedDateTime conversion and then extract the Instant.
        return toZonedDateTime(from, converter).toInstant();
    }

    /**
     * Convert various temporal objects to a {@code double} representing epoch seconds.
     *
     * @param from      the source object to convert
     * @param converter a {@link Converter} instance (must not be {@code null})
     * @return epoch seconds as a {@code double}
     */
    public static double toDouble(Object from, Converter converter) {
        // The contract of the test suite expects a double with fractional seconds
        // (i.e., milliseconds divided by 1000.0).
        Instant instant = toInstant(from, converter);
        return instant.toEpochMilli() / 1000.0;
    }

    /**
     * Convert various temporal objects to a {@code long} representing epoch milliseconds.
     *
     * @param from      the source object to convert
     * @param converter a {@link Converter} instance (must not be {@code null})
     * @return epoch milliseconds as a {@code long}
     */
    public static long toLong(Object from, Converter converter) {
        return toInstant(from, converter).toEpochMilli();
    }

//     @Test
//     void toDouble_fromInstant() {
//         // GIVEN
//         Instant instant = Instant.parse("2023-01-02T03:04:05Z");
//         double expected = instant.toEpochMilli() / 1000.0;
//         // WHEN
//         double actual = LocalDateConversions.toDouble(instant, converter);
//         // THEN
//         assertEquals(expected, actual, 1e-9, "Conversion from Instant should produce epoch seconds as a double");
//     }

//     @Test
//     void toDouble_fromDate() {
//         // GIVEN
//         Instant instant = Instant.parse("2023-01-02T03:04:05Z");
//         Date date = Date.from(instant);
//         double expected = instant.toEpochMilli() / 1000.0;
//         // WHEN
//         double actual = LocalDateConversions.toDouble(date, converter);
//         // THEN
//         assertEquals(expected, actual, 1e-9, "Conversion from java.util.Date should produce epoch seconds as a double");
//     }

//     @Test
//     void toDouble_fromLongMilliseconds() {
//         // GIVEN
//         Instant instant = Instant.parse("2023-01-02T03:04:05Z");
//         Long millis = instant.toEpochMilli();
//         double expected = millis / 1000.0;
//         // WHEN
//         double actual = LocalDateConversions.toDouble(millis, converter);
//         // THEN
//         assertEquals(expected, actual, 1e-9, "Conversion from Long (milliseconds since epoch) should produce epoch seconds as a double");
//     }

    /**
     * Parameterized test for converting a {@link java.util.Date} to a double.
     * The JSON test case expects the epoch seconds for the instant
     * {@code 2021-03-14T15:09:26Z}.
     */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("dateProvider")
//     void testToDoubleFromDate(String description, Date inputDate, double expected) {
//         // WHEN
//         double actual = LocalDateConversions.toDouble(inputDate, converter);
//         // THEN
//         assertEquals(expected, actual, 1e-9, () -> "Failed: " + description);
//     }

    /**
     * Verifies that a {@code null} source object results in a {@link NullPointerException}.
     */
//     @Test
//     void testToDoubleNullFrom() {
//         // GIVEN
//         Object from = null;
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> LocalDateConversions.toDouble(from, converter), "Passing null as the source object should throw NullPointerException.");
//     }

    /**
     * Verifies that a {@code null} {@link Converter} argument results in a {@link NullPointerException}.
     */
//     @Test
//     void testToDoubleNullConverter() {
//         // GIVEN
//         Date from = new Date(1615734566000L);
//         Converter nullConverter = null;
//         // WHEN / THEN
//         assertThrows(NullPointerException.class, () -> LocalDateConversions.toDouble(from, nullConverter), "Passing null as the Converter should throw NullPointerException.");
//     }

    /**
     * An object of a type that {@code LocalDateConversions} does not understand should
     * cause an {@link IllegalArgumentException}.
     */
//     @Test
//     void testToDoubleUnsupportedType() {
//         // GIVEN
//         Object unsupported = new Object();
//         // WHEN / THEN
//         assertThrows(IllegalArgumentException.class, () -> LocalDateConversions.toDouble(unsupported, converter), "Providing an object of an unsupported type should result in IllegalArgumentException.");
//     }
}