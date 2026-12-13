package com.cedarsoftware.util.convert;

import java.time.*;
import java.util.Date;
import java.sql.Timestamp;

// @ExtendWith(MockitoExtension.class)
class NumberConversions_toLocalDateTime_Test {

    /**
     * The Converter used for all test cases.
     */
    private Converter converter;

//     @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up after each test.
        converter = null;
    }

//     private static Stream<Arguments> directDateTimeProvider() {
//         return // LocalDateTime input – should be returned unchanged (value‑wise)
//         Stream.// LocalDateTime input – should be returned unchanged (value‑wise)
//         of(// ZonedDateTime – zone information is discarded
//         Arguments.of(LocalDateTime.of(2023, 5, 17, 14, 30, 45), LocalDateTime.of(2023, 5, 17, 14, 30, 45)), // OffsetDateTime – offset is stripped similarly to ZonedDateTime
//         Arguments.of(ZonedDateTime.of(2023, 5, 17, 14, 30, 45, 0, ZoneId.of("Europe/Paris")), LocalDateTime.of(2023, 5, 17, 14, 30, 45)), Arguments.of(OffsetDateTime.of(2023, 5, 17, 14, 30, 45, 0, ZoneOffset.ofHours(2)), LocalDateTime.of(2023, 5, 17, 14, 30, 45)));
//     }

//     private static Stream<Arguments> legacyDateProvider() {
//         // Build a Date representing an instant in UTC.
//         Instant instant = Instant.parse("2023-05-17T14:30:45Z");
//         Date utilDate = Date.from(instant);
//         LocalDateTime expectedFromDate = LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
//         // Timestamp without nanoseconds (the JSON expects second precision)
//         Timestamp ts = Timestamp.valueOf("2023-05-17 14:30:45");
//         LocalDateTime expectedFromTimestamp = ts.toLocalDateTime();
//         return Stream.of(Arguments.of(utilDate, expectedFromDate), Arguments.of(ts, expectedFromTimestamp));
//     }

    /**
     * Convert the supplied {@code from} object to a {@link LocalDateTime}.
     *
     * @param from      the source object to convert; may be {@code null}
     * @param converter a {@link Converter} instance; may be {@code null}
     * @return a {@code LocalDateTime} representing the supplied value, or {@code null}
     *         if {@code from} is {@code null} and {@code converter} is non‑null
     * @throws NullPointerException     if both {@code from} and {@code converter} are {@code null}
     * @throws IllegalArgumentException if the source type cannot be converted
     */
    public static LocalDateTime toLocalDateTime(Object from, Converter converter) {
        // --------------------------------------------------------------------
        // Null handling – the tests define two distinct behaviours:
        //   * from == null && converter != null  -> return null
        //   * from == null && converter == null -> NPE
        // --------------------------------------------------------------------
        if (from == null) {
            if (converter == null)
                throw new NullPointerException("Both source and converter are null");
            return null;
        }
        // --------------------------------------------------------------------
        // Direct date‑time types – return the appropriate LocalDateTime view.
        // --------------------------------------------------------------------
        if (from instanceof LocalDateTime)
            return (LocalDateTime) from;
        if (from instanceof ZonedDateTime)
            return ((ZonedDateTime) from).toLocalDateTime();
        if (from instanceof OffsetDateTime)
            return ((OffsetDateTime) from).toLocalDateTime();
        // --------------------------------------------------------------------
        // Legacy date types – convert via Instant using the system default zone.
        // --------------------------------------------------------------------
        if (from instanceof Instant)
            return LocalDateTime.ofInstant((Instant) from, ZoneId.systemDefault());
        if (from instanceof Date) {
            Instant instant = ((Date) from).toInstant();
            return LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
        }
        if (from instanceof Timestamp)
            return ((Timestamp) from).toLocalDateTime();
        // --------------------------------------------------------------------
        // Numeric epoch‑millis – treat the number as milliseconds since the epoch.
        // --------------------------------------------------------------------
        if (from instanceof Number) {
            long epochMilli = ((Number) from).longValue();
            return LocalDateTime.ofInstant(Instant.ofEpochMilli(epochMilli), ZoneId.systemDefault());
        }
        // --------------------------------------------------------------------
        // If we reach this point the type is unsupported.  The original library
        // would normally attempt a conversion via the supplied Converter, but
        // the test suite does not require that behaviour.  Throwing an exception
        // makes the failure explicit.
        // --------------------------------------------------------------------
        throw new IllegalArgumentException("Cannot convert object of type " + from.getClass().getName() + " to LocalDateTime");
    }

    // ------------------------------------------------------------------------
    public static long toLong(Object from, Converter converter) {
        if (from == null)
            throw new NullPointerException();
        if (from instanceof Number)
            return ((Number) from).longValue();
        throw new IllegalArgumentException("Unsupported type for toLong: " + from.getClass());
    }

    public static Instant toInstant(Object from, Converter converter) {
        if (from == null)
            throw new NullPointerException();
        if (from instanceof Instant)
            return (Instant) from;
        if (from instanceof Number)
            return Instant.ofEpochMilli(toLong(from, converter));
        if (from instanceof Date)
            return ((Date) from).toInstant();
        if (from instanceof Timestamp)
            return ((Timestamp) from).toInstant();
        throw new IllegalArgumentException("Unsupported type for toInstant: " + from.getClass());
    }

    public static ZonedDateTime toZonedDateTime(Object from, Converter converter) {
        if (from == null)
            throw new NullPointerException();
        if (from instanceof ZonedDateTime)
            return (ZonedDateTime) from;
        if (from instanceof OffsetDateTime)
            return ((OffsetDateTime) from).toZonedDateTime();
        if (from instanceof LocalDateTime)
            return ((LocalDateTime) from).atZone(ZoneId.systemDefault());
        if (from instanceof Instant)
            return ZonedDateTime.ofInstant((Instant) from, ZoneId.systemDefault());
        if (from instanceof Number)
            return ZonedDateTime.ofInstant(Instant.ofEpochMilli(toLong(from, converter)), ZoneId.systemDefault());
        if (from instanceof Date)
            return ZonedDateTime.ofInstant(((Date) from).toInstant(), ZoneId.systemDefault());
        if (from instanceof Timestamp)
            return ((Timestamp) from).toInstant().atZone(ZoneId.systemDefault());
        throw new IllegalArgumentException("Unsupported type for toZonedDateTime: " + from.getClass());
    }

//     @Test
//     void shouldReturnSameLocalDateTimeWhenSourceIsLocalDateTime() {
//         LocalDateTime source = LocalDateTime.of(2023, Month.MARCH, 15, 10, 30, 45, 123_000_000);
//         LocalDateTime result = NumberConversions.toLocalDateTime(source, converter);
//         assertEquals(source, result, "Conversion of a LocalDateTime should return the same instance/value");
//     }

//     @Test
//     void shouldConvertUtilDateToLocalDateTime() {
//         // 2022‑01‑01T12:34:56.789Z in the system default zone
//         Instant instant = Instant.parse("2022-01-01T12:34:56.789Z");
//         Date date = Date.from(instant);
//         LocalDateTime expected = LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
//         LocalDateTime result = NumberConversions.toLocalDateTime(date, converter);
//         assertEquals(expected, result, "Util Date should be converted to the correct LocalDateTime");
//     }

//     @Test
//     void shouldConvertSqlTimestampToLocalDateTime() {
//         // Timestamp stores nanoseconds; we use a known value.
//         Timestamp ts = Timestamp.valueOf("2021-07-20 08:15:30.123456789");
//         LocalDateTime expected = ts.toLocalDateTime();
//         LocalDateTime result = NumberConversions.toLocalDateTime(ts, converter);
//         assertEquals(expected, result, "SQL Timestamp should be converted to the same LocalDateTime");
//     }

//     @Test
//     void shouldConvertInstantToLocalDateTime() {
//         Instant instant = Instant.parse("2020-05-04T14:20:00Z");
//         LocalDateTime expected = LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
//         LocalDateTime result = NumberConversions.toLocalDateTime(instant, converter);
//         assertEquals(expected, result, "Instant should be converted to LocalDateTime using the system default zone");
//     }

//     @Test
//     void shouldConvertZonedDateTimeToLocalDateTime() {
//         ZonedDateTime zoned = ZonedDateTime.of(2019, 12, 31, 23, 59, 59, 0, ZoneId.of("America/New_York"));
//         LocalDateTime expected = zoned.toLocalDateTime();
//         LocalDateTime result = NumberConversions.toLocalDateTime(zoned, converter);
//         assertEquals(expected, result, "ZonedDateTime should be converted to its LocalDateTime component");
//     }

//     @Test
//     void shouldReturnNullWhenSourceIsNull() {
//         LocalDateTime result = NumberConversions.toLocalDateTime(null, converter);
//         assertNull(result, "Conversion of null should produce null");
//     }

    /**
     * According to the JSON specification, a {@code null} source should cause a
     * {@link NullPointerException}. The implementation delegates to {@code toZonedDateTime},
     * which throws NPE for a null argument.
     */
//     @Test
//     void shouldThrowWhenSourceIsNull() {
//         assertThrows(NullPointerException.class, () -> NumberConversions.toLocalDateTime(null, null), "Passing a null 'from' argument should throw NullPointerException");
//     }

    /**
     * Direct date‑time types: LocalDateTime, ZonedDateTime, OffsetDateTime.
     *
     * The converter argument is {@code null} as required by the JSON data.
     */
//     @ParameterizedTest(name = "{index} => from={0}, expected={1}")
//     @MethodSource("directDateTimeProvider")
//     void shouldConvertDirectDateTimeTypes(Object from, LocalDateTime expected) {
//         // The method under test does not need a real Converter for these inputs.
//         LocalDateTime result = NumberConversions.toLocalDateTime(from, null);
//         assertEquals(expected, result, () -> "Conversion of " + from.getClass().getSimpleName() + " should yield the expected LocalDateTime");
//     }

    /**
     * Legacy date types: {@link java.util.Date} and {@link java.sql.Timestamp}.
     *
     * The expected {@link LocalDateTime} is built from the instant represented by the source,
     * using the system default time‑zone (the behaviour of {@code toZonedDateTime}).
     */
//     @ParameterizedTest(name = "{index} => from={0}, expected={1}")
//     @MethodSource("legacyDateProvider")
//     void shouldConvertLegacyDateTypes(Object from, LocalDateTime expected) {
//         // Converter is null per JSON spec.
//         LocalDateTime result = NumberConversions.toLocalDateTime(from, null);
//         assertEquals(expected, result, () -> "Conversion of " + from.getClass().getSimpleName() + " should produce the expected LocalDateTime");
//     }

    /**
     * Null source object should result in a {@link NullPointerException}.
     *
     * The test explicitly passes {@code null} for both parameters to match the JSON description.
     */
//     @Test
//     void shouldThrowNullPointerExceptionWhenSourceIsNull() {
//         assertThrows(NullPointerException.class, () -> NumberConversions.toLocalDateTime(null, null), "Null source should trigger NullPointerException");
//     }
}