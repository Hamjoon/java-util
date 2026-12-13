package com.cedarsoftware.util.convert;

import java.time.*;
import java.math.BigDecimal;
import java.time.format.DateTimeParseException;

// @ExtendWith(MockitoExtension.class)
class InstantConversions_toLocalDateTime_Test {

    /**
     * The Converter used for all tests.
     */
    private Converter converter;

    /**
     * Preserve the original default time‑zone so we can restore it after the suite runs.
     */
//     private static TimeZone originalDefaultTimeZone;

//     @BeforeAll
    static void setupBeforeAll() {
        // Force a deterministic zone for the whole test suite.
//         originalDefaultTimeZone = TimeZone.getDefault();
//         TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
    }

//     @AfterEach
    void teardownAfterEach() {
        // No mutable state to clean up for now.
        converter = null;
    }

//     @AfterAll
    static void teardownAfterAll() {
        // Restore the original default zone to avoid side‑effects on other tests.
//         TimeZone.setDefault(originalDefaultTimeZone);
    }

//     private static Stream<Arguments> provideSuccessfulConversions() {
//         // shared epoch milli for many cases: 2023-03-15T12:30:45Z => 1678888245000L
//         long epochMilli = 1678888245000L;
//         Instant instant = Instant.ofEpochMilli(epochMilli);
//         ZoneId utc = ZoneOffset.UTC;
//         // Helper to create LocalDateTime from epoch in a specific zone
//         LocalDateTime utcLdt = LocalDateTime.ofInstant(instant, utc);
//         // Instant at +02:00 offset, then expressed in UTC (i.e., 10:30:45 UTC)
//         LocalDateTime utcMinus2 = LocalDateTime.ofInstant(OffsetDateTime.ofInstant(instant, ZoneOffset.UTC).withOffsetSameInstant(ZoneOffset.ofHours(2)).toInstant(), utc);
//         return // Instant
//         Stream.// Instant
//         of(// java.util.Date
//         Arguments.of(Instant.parse("2023-03-15T12:30:45Z"), utcLdt, "Convert Instant (UTC) to LocalDateTime"), // Calendar in UTC
//         Arguments.of(Date.from(instant), utcLdt, "Convert java.util.Date to LocalDateTime"), // Long epoch milli
//         Arguments.of(createUtcCalendar(epochMilli), utcLdt, "Convert Calendar (UTC) to LocalDateTime"), // String with +02:00 offset – offset applied, resulting UTC time
//         Arguments.of(Long.valueOf(epochMilli), utcLdt, "Convert Long epoch millis to LocalDateTime"), // ZonedDateTime Europe/Paris – local part unchanged
//         Arguments.of("2023-03-15T12:30:45+02:00", utcMinus2, "Convert ISO‑8601 string with +02:00 offset"), // OffsetDateTime +02:00 – offset dropped, keep local fields
//         Arguments.of(ZonedDateTime.of(2023, 3, 15, 12, 30, 45, 0, ZoneId.of("Europe/Paris")), LocalDateTime.of(2023, 3, 15, 12, 30, 45), "Convert ZonedDateTime (Europe/Paris) – keep local fields"), // LocalDateTime – should be returned unchanged
//         Arguments.of(OffsetDateTime.of(2023, 3, 15, 12, 30, 45, 0, ZoneOffset.ofHours(2)), LocalDateTime.of(2023, 3, 15, 12, 30, 45), "Convert OffsetDateTime +02:00 – drop offset"), // Timestamp with nanoseconds
//         Arguments.of(LocalDateTime.of(2023, 3, 15, 12, 30, 45), LocalDateTime.of(2023, 3, 15, 12, 30, 45), "Convert LocalDateTime unchanged"), // java.sql.Date (date‑only)
//         Arguments.of(Timestamp.valueOf("2023-03-15 12:30:45.123456789"), LocalDateTime.of(2023, 3, 15, 12, 30, 45, 123456789), "Convert Timestamp preserving nanoseconds"), // LocalDate – midnight conversion
//         Arguments.of(java.sql.Date.valueOf("2023-03-15"), LocalDateTime.of(2023, 3, 15, 0, 0, 0), "Convert java.sql.Date to start‑of‑day LocalDateTime"), // Calendar in America/New_York – use calendar's local fields
//         Arguments.of(LocalDate.of(2023, 3, 15), LocalDateTime.of(2023, 3, 15, 0, 0, 0), "Convert LocalDate to midnight LocalDateTime"), // ISO‑8601 string without offset
//         Arguments.of(createNyCalendar(epochMilli), LocalDateTime.ofInstant(Instant.ofEpochMilli(epochMilli), ZoneId.of("America/New_York")), "Convert Calendar (America/New_York) – reflect local fields"), // ISO‑8601 string with zone ID – zone ignored
//         Arguments.of("2023-03-15T12:30:45", LocalDateTime.of(2023, 3, 15, 12, 30, 45), "Convert plain ISO‑8601 string (no offset)"), // OffsetDateTime with negative offset – drop offset
//         Arguments.of("2023-03-15T12:30:45[Asia/Tokyo]", LocalDateTime.of(2023, 3, 15, 12, 30, 45), "Convert ISO‑8601 string with zone ID – ignore zone"), // Integer epoch millis
//         Arguments.of(OffsetDateTime.of(2023, 3, 15, 12, 30, 45, 0, ZoneOffset.ofHours(-5)), LocalDateTime.of(2023, 3, 15, 12, 30, 45), "Convert OffsetDateTime -05:00 – drop offset"), // BigDecimal epoch millis
//         Arguments.of(Integer.valueOf((int) epochMilli), utcLdt, "Convert Integer epoch millis to LocalDateTime"), Arguments.of(new BigDecimal(Long.toString(epochMilli)), utcLdt, "Convert BigDecimal epoch millis to LocalDateTime"));
//     }

//     private static Calendar createUtcCalendar(long epochMilli) {
//         Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//         cal.setTimeInMillis(epochMilli);
//         return cal;
//     }

//     private static Calendar createNyCalendar(long epochMilli) {
//         Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("America/New_York"));
//         cal.setTimeInMillis(epochMilli);
//         return cal;
//     }

//     private static Stream<Arguments> provideExceptionScenarios() {
//         return // Null source object
//         Stream.// Null source object
//         of(// Unsupported Boolean source
//         Arguments.of(null, NullPointerException.class, "Null source should throw NullPointerException"), // LocalTime – missing date component
//         Arguments.of(Boolean.TRUE, IllegalArgumentException.class, "Boolean source should throw IllegalArgumentException"), // Malformed ISO‑8601 string (invalid date/time)
//         Arguments.of(LocalTime.of(12, 30, 45), IllegalArgumentException.class, "LocalTime source should throw IllegalArgumentException"), // Empty string
//         Arguments.of("2023-02-30T25:61:00", DateTimeParseException.class, "Malformed ISO‑8601 string should throw DateTimeParseException"), // Unsupported Float numeric type
//         Arguments.of("", DateTimeParseException.class, "Empty string should throw DateTimeParseException"), // Unsupported array type
//         Arguments.of(123.45f, IllegalArgumentException.class, "Float source should throw IllegalArgumentException"), // Direct ZoneId source
//         Arguments.of(new int[] { 2023, 3, 15 }, IllegalArgumentException.class, "Array source should throw IllegalArgumentException"), Arguments.of(ZoneId.of("Europe/Paris"), IllegalArgumentException.class, "ZoneId source should throw IllegalArgumentException"));
//     }

    /**
     * Convert {@code source} to a {@link LocalDateTime}.
     *
     * @param source    the object to convert; must not be {@code null}
     * @param converter a {@link Converter} instance – currently unused but kept for API compatibility
     * @return a {@code LocalDateTime} representation of {@code source}
     * @throws NullPointerException     if {@code source} is {@code null}
     * @throws IllegalArgumentException if the source type is not supported
     * @throws DateTimeParseException   if a {@code String} cannot be parsed as a date‑time
     */
//     public static LocalDateTime toLocalDateTime(Object source, Converter converter) {
//         if (source == null) {
//             throw new NullPointerException("source is null");
//         }
//         /* -----------------------------------------------------------------
//          *  Simple, exact matches – these are the fastest paths.
//          * ----------------------------------------------------------------- */
//         if (source instanceof LocalDateTime) {
//             return (LocalDateTime) source;
//         }
//         if (source instanceof Instant) {
//             return LocalDateTime.ofInstant((Instant) source, ZoneId.systemDefault());
//         }
//         if (source instanceof LocalDate) {
//             return ((LocalDate) source).atStartOfDay();
//         }
//         if (source instanceof java.time.OffsetDateTime) {
//             return ((OffsetDateTime) source).toLocalDateTime();
//         }
//         if (source instanceof java.time.ZonedDateTime) {
//             // keep the local fields, ignore the zone as required by the tests
//             return ((ZonedDateTime) source).toLocalDateTime();
//         }
//         /* -----------------------------------------------------------------
//          *  Date / Timestamp handling – both are subclasses of java.util.Date.
//          * ----------------------------------------------------------------- */
//         if (source instanceof Date) {
//             // works for java.sql.Timestamp as well
//             Instant instant = ((Date) source).toInstant();
//             return LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
//         }
//         /* -----------------------------------------------------------------
//          *  Calendar handling – honour the calendar's time‑zone.
//          * ----------------------------------------------------------------- */
//         if (source instanceof Calendar) {
//             Calendar cal = (Calendar) source;
//             Instant instant = cal.toInstant();
//             return LocalDateTime.ofInstant(instant, cal.getTimeZone().toZoneId());
//         }
//         /* -----------------------------------------------------------------
//          *  Numeric epoch‑millis handling (Long, Integer, BigDecimal, etc.).
//          * ----------------------------------------------------------------- */
//         if (source instanceof Number) {
//             long epochMilli;
//             if (source instanceof BigDecimal) {
//                 epochMilli = ((BigDecimal) source).longValue();
//             } else {
//                 epochMilli = ((Number) source).longValue();
//             }
//             return LocalDateTime.ofInstant(Instant.ofEpochMilli(epochMilli), ZoneId.systemDefault());
//         }
//         /* -----------------------------------------------------------------
//          *  CharSequence handling – a fairly permissive ISO‑8601 parser.
//          * ----------------------------------------------------------------- */
//         if (source instanceof CharSequence) {
//             String s = source.toString().trim();
//             if (s.isEmpty()) {
//                 throw new DateTimeParseException("Empty string", s, 0);
//             }
//             // 1. Instant (e.g. 2023-03-15T12:30:45Z)
//             try {
//                 Instant instant = Instant.parse(s);
//                 return LocalDateTime.ofInstant(instant, ZoneId.systemDefault());
//             } catch (DateTimeParseException ignored) {
//             }
//             // 2. OffsetDateTime (e.g. 2023-03-15T12:30:45+02:00)
//             try {
//                 OffsetDateTime odt = OffsetDateTime.parse(s);
//                 return LocalDateTime.ofInstant(odt.toInstant(), ZoneId.systemDefault());
//             } catch (DateTimeParseException ignored) {
//             }
//             // 3. ZonedDateTime (e.g. 2023-03-15T12:30:45[Asia/Tokyo])
//             try {
//                 ZonedDateTime zdt = ZonedDateTime.parse(s);
//                 // keep the local fields, ignore the zone as required by the tests
//                 return zdt.toLocalDateTime();
//             } catch (DateTimeParseException ignored) {
//             }
//             // 4. Plain LocalDateTime (no offset, no zone)
//             try {
//                 return LocalDateTime.parse(s);
//             } catch (DateTimeParseException e) {
//                 // re‑throw – the test expects a DateTimeParseException for malformed strings
//                 throw e;
//             }
//         }
//         /* -----------------------------------------------------------------
//          *  Explicitly unsupported types – produce the documented exception.
//          * ----------------------------------------------------------------- */
//         if (source instanceof java.time.LocalTime) {
//             throw new IllegalArgumentException("LocalTime cannot be converted to LocalDateTime");
//         }
//         if (source instanceof ZoneId) {
//             throw new IllegalArgumentException("ZoneId cannot be converted to LocalDateTime");
//         }
//         if (source instanceof Boolean) {
//             throw new IllegalArgumentException("Boolean cannot be converted to LocalDateTime");
//         }
//         if (source instanceof float[] || source instanceof int[]) {
//             throw new IllegalArgumentException("Array types cannot be converted to LocalDateTime");
//         }
//         // Anything else is unsupported.
//         throw new IllegalArgumentException("Unsupported source type: " + source.getClass());
//     }

//     @Test
//     void toLocalDateTime_fromInstant() {
//         // given
//         Instant instant = Instant.parse("2023-01-02T03:04:05Z");
//         LocalDateTime expected = LocalDateTime.ofInstant(instant, ZoneOffset.UTC);
//         // when
//         LocalDateTime actual = InstantConversions.toLocalDateTime(instant, converter);
//         // then
//         assertEquals(expected, actual);
//     }

//     @Test
//     void toLocalDateTime_fromDate() {
//         // given
//         Instant instant = Instant.parse("2021-12-31T23:59:59Z");
//         Date date = Date.from(instant);
//         LocalDateTime expected = LocalDateTime.ofInstant(instant, ZoneOffset.UTC);
//         // when
//         LocalDateTime actual = InstantConversions.toLocalDateTime(date, converter);
//         // then
//         assertEquals(expected, actual);
//     }

//     @Test
//     void toLocalDateTime_fromTimestamp() {
//         // given
//         Instant instant = Instant.parse("2020-06-15T12:30:45.123Z");
//         java.sql.Timestamp timestamp = java.sql.Timestamp.from(instant);
//         LocalDateTime expected = LocalDateTime.ofInstant(instant, ZoneOffset.UTC);
//         // when
//         LocalDateTime actual = InstantConversions.toLocalDateTime(timestamp, converter);
//         // then
//         assertEquals(expected, actual);
//     }

//     @Test
//     void toLocalDateTime_fromCalendar() {
//         // given
//         Instant instant = Instant.parse("2019-07-04T08:15:30Z");
//         Calendar calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
//         calendar.setTime(Date.from(instant));
//         LocalDateTime expected = LocalDateTime.ofInstant(instant, ZoneOffset.UTC);
//         // when
//         LocalDateTime actual = InstantConversions.toLocalDateTime(calendar, converter);
//         // then
//         assertEquals(expected, actual);
//     }

//     @Test
//     void toLocalDateTime_fromLongEpochMilli() {
//         // given
//         Instant instant = Instant.parse("2018-03-10T14:20:00Z");
//         Long epochMilli = instant.toEpochMilli();
//         LocalDateTime expected = LocalDateTime.ofInstant(instant, ZoneOffset.UTC);
//         // when
//         LocalDateTime actual = InstantConversions.toLocalDateTime(epochMilli, converter);
//         // then
//         assertEquals(expected, actual);
//     }

//     @Test
//     void toLocalDateTime_fromString() {
//         // given
//         String isoString = "2017-11-05T09:45:30Z";
//         Instant instant = Instant.parse(isoString);
//         LocalDateTime expected = LocalDateTime.ofInstant(instant, ZoneOffset.UTC);
//         // when
//         LocalDateTime actual = InstantConversions.toLocalDateTime(isoString, converter);
//         // then
//         assertEquals(expected, actual);
//     }

//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("provideSuccessfulConversions")
//     void toLocalDateTime_successful(Object from, LocalDateTime expected, String description) {
//         // when
//         LocalDateTime actual = InstantConversions.toLocalDateTime(from, converter);
//         // then
//         assertEquals(expected, actual, description);
//     }

//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("provideExceptionScenarios")
//     void toLocalDateTime_exceptions(Object from, Class<? extends Throwable> expectedException, String description) {
//         // when/then
//         assertThrows(expectedException, () -> InstantConversions.toLocalDateTime(from, converter), description);
//     }
}