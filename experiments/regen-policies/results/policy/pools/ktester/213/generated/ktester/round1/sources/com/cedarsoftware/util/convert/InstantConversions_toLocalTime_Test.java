package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import java.time.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import static com.cedarsoftware.util.convert.MapConversions.INSTANT;
import java.time.format.DateTimeParseException;

class InstantConversions_toLocalTime_Test {

    private Converter converter;

    @BeforeEach
    void setupBeforeEach() {
        // The Converter can be used with default options – it contains all built‑in conversions.
        // The no‑arg constructor was removed; we now create it with default {@link ConverterOptions}.
//         converter = new Converter(new ConverterOptions());
    }

    private static Stream<Arguments> validConversionProvider() {
        return Stream.of(// Instant epoch (0)
        Arguments.of("Instant epoch → 00:00", Instant.ofEpochSecond(0), LocalTime.of(0, 0)), // java.util.Date epoch millis 0
        Arguments.of("Date epoch millis 0 → 00:00", new Date(0L), LocalTime.of(0, 0)), // Calendar UTC+02:00 epoch 0 → 02:00
        Arguments.of("Calendar UTC+02:00 epoch 0 → 02:00", createCalendar("UTC+02:00", 0L), LocalTime.of(2, 0)), // Long epoch millis 0
        Arguments.of("Long 0 → 00:00", Long.valueOf(0L), LocalTime.of(0, 0)), // ISO‑8601 UTC string
        Arguments.of("String \"2023-03-25T15:30:45Z\" → 15:30:45", "2023-03-25T15:30:45Z", LocalTime.of(15, 30, 45)));
    }

    private static Stream<Arguments> additionalValidConversionProvider() {
        return Stream.of(// Instant at end of year with nanos
        Arguments.of("Instant 2023‑12‑31T23:59:59.999Z → 23:59:59.999", Instant.parse("2023-12-31T23:59:59.999Z"), LocalTime.of(23, 59, 59, 999_000_000)), // Date one millisecond before epoch
        Arguments.of("Date -1ms → 23:59:59.999", new Date(-1L), LocalTime.of(23, 59, 59, 999_000_000)), // Calendar UTC‑05:00 epoch 0 → 19:00
        Arguments.of("Calendar UTC‑05:00 epoch 0 → 19:00", createCalendar("UTC-05:00", 0L), LocalTime.of(19, 0)), // Long one day after epoch → 00:00
        Arguments.of("Long 86_400_000ms → 00:00", Long.valueOf(86_400_000L), LocalTime.of(0, 0)), // ISO‑8601 with +02:00 offset → 13:30:45 UTC
        Arguments.of("String \"2023-03-25T15:30:45+02:00\" → 13:30:45", "2023-03-25T15:30:45+02:00", LocalTime.of(13, 30, 45)), // Timestamp with nanoseconds
        Arguments.of("Timestamp 2023‑03‑25 15:30:45.123456789 → 15:30:45.123456789", Timestamp.valueOf("2023-03-25 15:30:45.123456789"), LocalTime.of(15, 30, 45, 123_456_789)), // LocalDateTime (system default zone is UTC in CI)
        Arguments.of("LocalDateTime 2023‑03‑25T08:15:30 → 08:15:30", LocalDateTime.of(2023, 3, 25, 8, 15, 30), LocalTime.of(8, 15, 30)), // LocalDate → midnight
        Arguments.of("LocalDate 2023‑03‑25 → 00:00", LocalDate.of(2023, 3, 25), LocalTime.of(0, 0)), // ZonedDateTime with -03:00 offset → 01:00 UTC
        Arguments.of("ZonedDateTime -03:00 → 01:00", ZonedDateTime.of(2023, 3, 25, 22, 0, 0, 0, ZoneOffset.ofHours(-3)), LocalTime.of(1, 0)), // OffsetDateTime +05:00 → 00:45 UTC
        Arguments.of("OffsetDateTime +05:00 → 00:45", OffsetDateTime.of(2023, 3, 25, 5, 45, 0, 0, ZoneOffset.ofHours(5)), LocalTime.of(0, 45)), // AtomicLong epoch millis 0
        Arguments.of("AtomicLong 0 → 00:00", new AtomicLong(0L), LocalTime.of(0, 0)), // BigDecimal 0
        Arguments.of("BigDecimal 0 → 00:00", BigDecimal.valueOf(0), LocalTime.of(0, 0)), // BigInteger 0
        Arguments.of("BigInteger 0 → 00:00", BigInteger.valueOf(0), LocalTime.of(0, 0)), // Map containing INSTANT key (1 hour after epoch)
        Arguments.of("Map with INSTANT → 01:00", Map.of(INSTANT, Instant.ofEpochSecond(3600)), LocalTime.of(1, 0)));
    }

    /**
     * Creates a {@link Calendar} in the given time‑zone with the supplied epoch‑millis.
     */
    private static Calendar createCalendar(String tzId, long epochMillis) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone(tzId));
        cal.setTimeInMillis(epochMillis);
        return cal;
    }

//     private static Stream<Arguments> exceptionConversionProvider() {
//         return Stream.of(// Null source
//         Arguments.of("null source → NPE", null, new Converter(new ConverterOptions()), NullPointerException.class), // Unsupported Boolean
//         Arguments.of("Boolean source → IAE", Boolean.TRUE, new Converter(new ConverterOptions()), IllegalArgumentException.class), // Null converter with valid source
//         Arguments.of("null converter → NPE", Instant.now(), null, NullPointerException.class), // Malformed string
//         Arguments.of("Invalid string → DateTimeParseException", "not-a-date-time", new Converter(new ConverterOptions()), DateTimeParseException.class), // Map without INSTANT key
//         Arguments.of("Map missing INSTANT key → IAE", Map.of("someKey", Instant.now()), new Converter(new ConverterOptions()), IllegalArgumentException.class), // Map with INSTANT key but wrong value type
//         Arguments.of("Map INSTANT with non‑Instant value → IAE", Map.of(INSTANT, "not-an-instant"), new Converter(new ConverterOptions()), IllegalArgumentException.class), // Unsupported Float type
//         Arguments.of("Float source → IAE", Float.valueOf(123.45f), new Converter(new ConverterOptions()), IllegalArgumentException.class), // Plain Object
//         Arguments.of("Plain Object source → IAE", new Object(), new Converter(new ConverterOptions()), IllegalArgumentException.class));
//     }

    @Test
    void toLocalTime_fromInstant() {
        // 2021‑01‑01T12:34:56.123456789Z
        Instant instant = Instant.ofEpochSecond(1609502096L, 123_456_789);
        LocalTime expected = LocalTime.of(12, 34, 56, 123_456_789);
        LocalTime actual = InstantConversions.toLocalTime(instant, converter);
        assertEquals(expected, actual);
    }

    @Test
    void toLocalTime_fromDate() {
        // Date representing the same instant as above
        Instant instant = Instant.ofEpochSecond(1609502096L, 123_456_789);
        Date date = Date.from(instant);
        // InstantConversions uses UTC when converting a Date → ZonedDateTime
        LocalTime expected = instant.atZone(ZoneOffset.UTC).toLocalTime();
        LocalTime actual = InstantConversions.toLocalTime(date, converter);
        assertEquals(expected, actual);
    }

    @Test
    void toLocalTime_fromTimestamp() {
        // Timestamp (java.sql) also carries nanosecond precision
        Timestamp ts = Timestamp.from(Instant.ofEpochSecond(1609502096L, 987_654_321));
        LocalTime expected = ts.toInstant().atZone(ZoneOffset.UTC).toLocalTime();
        LocalTime actual = InstantConversions.toLocalTime(ts, converter);
        assertEquals(expected, actual);
    }

    @Test
    void toLocalTime_fromLocalTime() {
        LocalTime time = LocalTime.of(23, 59, 58, 999_999_999);
        LocalTime actual = InstantConversions.toLocalTime(time, converter);
        assertEquals(time, actual);
    }

    @Test
    void toLocalTime_fromZonedDateTime() {
        ZonedDateTime zdt = ZonedDateTime.of(2022, 5, 15, 8, 15, 30, 555_000_000, ZoneId.of("America/New_York"));
        // toZonedDateTime will keep the zone; toLocalTime simply drops it
        LocalTime expected = zdt.toLocalTime();
        LocalTime actual = InstantConversions.toLocalTime(zdt, converter);
        assertEquals(expected, actual);
    }

    @Test
    void toLocalTime_fromOffsetDateTime() {
        OffsetDateTime odt = OffsetDateTime.of(2022, 5, 15, 8, 15, 30, 555_000_000, ZoneOffset.ofHours(-4));
        LocalTime expected = odt.toLocalTime();
        LocalTime actual = InstantConversions.toLocalTime(odt, converter);
        assertEquals(expected, actual);
    }

    @Test
    void toLocalTime_fromCalendar() {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(Instant.ofEpochSecond(1609502096L, 123_456_789).toEpochMilli());
        LocalTime expected = Instant.ofEpochMilli(cal.getTimeInMillis()).atZone(ZoneOffset.UTC).toLocalTime();
        LocalTime actual = InstantConversions.toLocalTime(cal, converter);
        assertEquals(expected, actual);
    }

    @Test
    void toLocalTime_fromMapContainingInstant() {
        // Map that represents an Instant (key defined in MapConversions.INSTANT)
        Instant instant = Instant.ofEpochSecond(1609502096L, 0);
        Map<String, Object> map = new HashMap<>();
        map.put(MapConversions.INSTANT, instant);
        LocalTime expected = instant.atZone(ZoneOffset.UTC).toLocalTime();
        LocalTime actual = InstantConversions.toLocalTime(map, converter);
        assertEquals(expected, actual);
    }

    /**
     * Valid conversions – first group from JSON.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validConversionProvider")
    void toLocalTime_validConversions(String description, Object source, LocalTime expected) {
        LocalTime actual = InstantConversions.toLocalTime(source, converter);
        assertEquals(expected, actual, description);
    }

    /**
     * Additional valid conversions – second group from JSON.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("additionalValidConversionProvider")
    void toLocalTime_additionalValidConversions(String description, Object source, LocalTime expected) {
        LocalTime actual = InstantConversions.toLocalTime(source, converter);
        assertEquals(expected, actual, description);
    }

    /**
     * Invalid or exceptional conversions – expecting exceptions.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("exceptionConversionProvider")
    void toLocalTime_exceptionScenarios(String description, Object source, Converter conv, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> InstantConversions.toLocalTime(source, conv), description);
    }
}