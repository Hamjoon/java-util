package com.cedarsoftware.util.convert;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import java.time.format.DateTimeParseException;

@ExtendWith(MockitoExtension.class)
class InstantConversions_toLocalDateTime_Test {

    /**
     * The Converter used for all tests.
     */
    private Converter converter;

    /**
     * Preserve the original default time‑zone so we can restore it after the suite runs.
     */
    private static TimeZone originalDefaultTimeZone;

    @BeforeAll
    static void setupBeforeAll() {
        // Force a deterministic zone for the whole test suite.
        originalDefaultTimeZone = TimeZone.getDefault();
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
    }

    @BeforeEach
    void setupBeforeEach() {
        // The Converter now requires a ConverterOptions instance.
//         converter = new Converter(new ConverterOptions());
    }

    @AfterEach
    void teardownAfterEach() {
        // No mutable state to clean up for now.
        converter = null;
    }

    @AfterAll
    static void teardownAfterAll() {
        // Restore the original default zone to avoid side‑effects on other tests.
        TimeZone.setDefault(originalDefaultTimeZone);
    }

    private static Stream<Arguments> provideSuccessfulConversions() {
        // shared epoch milli for many cases: 2023-03-15T12:30:45Z => 1678888245000L
        long epochMilli = 1678888245000L;
        Instant instant = Instant.ofEpochMilli(epochMilli);
        ZoneId utc = ZoneOffset.UTC;
        // Helper to create LocalDateTime from epoch in a specific zone
        LocalDateTime utcLdt = LocalDateTime.ofInstant(instant, utc);
        // Instant at +02:00 offset, then expressed in UTC (i.e., 10:30:45 UTC)
        LocalDateTime utcMinus2 = LocalDateTime.ofInstant(OffsetDateTime.ofInstant(instant, ZoneOffset.UTC).withOffsetSameInstant(ZoneOffset.ofHours(2)).toInstant(), utc);
        return Stream.of(// Instant
        Arguments.of(Instant.parse("2023-03-15T12:30:45Z"), utcLdt, "Convert Instant (UTC) to LocalDateTime"), // java.util.Date
        Arguments.of(Date.from(instant), utcLdt, "Convert java.util.Date to LocalDateTime"), // Calendar in UTC
        Arguments.of(createUtcCalendar(epochMilli), utcLdt, "Convert Calendar (UTC) to LocalDateTime"), // Long epoch milli
        Arguments.of(Long.valueOf(epochMilli), utcLdt, "Convert Long epoch millis to LocalDateTime"), // String with +02:00 offset – offset applied, resulting UTC time
        Arguments.of("2023-03-15T12:30:45+02:00", utcMinus2, "Convert ISO‑8601 string with +02:00 offset"), // ZonedDateTime Europe/Paris – local part unchanged
        Arguments.of(ZonedDateTime.of(2023, 3, 15, 12, 30, 45, 0, ZoneId.of("Europe/Paris")), LocalDateTime.of(2023, 3, 15, 12, 30, 45), "Convert ZonedDateTime (Europe/Paris) – keep local fields"), // OffsetDateTime +02:00 – offset dropped, keep local fields
        Arguments.of(OffsetDateTime.of(2023, 3, 15, 12, 30, 45, 0, ZoneOffset.ofHours(2)), LocalDateTime.of(2023, 3, 15, 12, 30, 45), "Convert OffsetDateTime +02:00 – drop offset"), // LocalDateTime – should be returned unchanged
        Arguments.of(LocalDateTime.of(2023, 3, 15, 12, 30, 45), LocalDateTime.of(2023, 3, 15, 12, 30, 45), "Convert LocalDateTime unchanged"), // Timestamp with nanoseconds
        Arguments.of(Timestamp.valueOf("2023-03-15 12:30:45.123456789"), LocalDateTime.of(2023, 3, 15, 12, 30, 45, 123456789), "Convert Timestamp preserving nanoseconds"), // java.sql.Date (date‑only)
        Arguments.of(java.sql.Date.valueOf("2023-03-15"), LocalDateTime.of(2023, 3, 15, 0, 0, 0), "Convert java.sql.Date to start‑of‑day LocalDateTime"), // LocalDate – midnight conversion
        Arguments.of(LocalDate.of(2023, 3, 15), LocalDateTime.of(2023, 3, 15, 0, 0, 0), "Convert LocalDate to midnight LocalDateTime"), // Calendar in America/New_York – use calendar's local fields
        Arguments.of(createNyCalendar(epochMilli), LocalDateTime.ofInstant(Instant.ofEpochMilli(epochMilli), ZoneId.of("America/New_York")), "Convert Calendar (America/New_York) – reflect local fields"), // ISO‑8601 string without offset
        Arguments.of("2023-03-15T12:30:45", LocalDateTime.of(2023, 3, 15, 12, 30, 45), "Convert plain ISO‑8601 string (no offset)"), // ISO‑8601 string with zone ID – zone ignored
        Arguments.of("2023-03-15T12:30:45[Asia/Tokyo]", LocalDateTime.of(2023, 3, 15, 12, 30, 45), "Convert ISO‑8601 string with zone ID – ignore zone"), // OffsetDateTime with negative offset – drop offset
        Arguments.of(OffsetDateTime.of(2023, 3, 15, 12, 30, 45, 0, ZoneOffset.ofHours(-5)), LocalDateTime.of(2023, 3, 15, 12, 30, 45), "Convert OffsetDateTime -05:00 – drop offset"), // Integer epoch millis
        Arguments.of(Integer.valueOf((int) epochMilli), utcLdt, "Convert Integer epoch millis to LocalDateTime"), // BigDecimal epoch millis
        Arguments.of(new BigDecimal(Long.toString(epochMilli)), utcLdt, "Convert BigDecimal epoch millis to LocalDateTime"));
    }

    private static Calendar createUtcCalendar(long epochMilli) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.setTimeInMillis(epochMilli);
        return cal;
    }

    private static Calendar createNyCalendar(long epochMilli) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("America/New_York"));
        cal.setTimeInMillis(epochMilli);
        return cal;
    }

    private static Stream<Arguments> provideExceptionScenarios() {
        return Stream.of(// Null source object
        Arguments.of(null, NullPointerException.class, "Null source should throw NullPointerException"), // Unsupported Boolean source
        Arguments.of(Boolean.TRUE, IllegalArgumentException.class, "Boolean source should throw IllegalArgumentException"), // LocalTime – missing date component
        Arguments.of(LocalTime.of(12, 30, 45), IllegalArgumentException.class, "LocalTime source should throw IllegalArgumentException"), // Malformed ISO‑8601 string (invalid date/time)
        Arguments.of("2023-02-30T25:61:00", DateTimeParseException.class, "Malformed ISO‑8601 string should throw DateTimeParseException"), // Empty string
        Arguments.of("", DateTimeParseException.class, "Empty string should throw DateTimeParseException"), // Unsupported Float numeric type
        Arguments.of(123.45f, IllegalArgumentException.class, "Float source should throw IllegalArgumentException"), // Unsupported array type
        Arguments.of(new int[] { 2023, 3, 15 }, IllegalArgumentException.class, "Array source should throw IllegalArgumentException"), // Direct ZoneId source
        Arguments.of(ZoneId.of("Europe/Paris"), IllegalArgumentException.class, "ZoneId source should throw IllegalArgumentException"));
    }

    @Test
    void toLocalDateTime_fromInstant() {
        // given
        Instant instant = Instant.parse("2023-01-02T03:04:05Z");
        LocalDateTime expected = LocalDateTime.ofInstant(instant, ZoneOffset.UTC);
        // when
        LocalDateTime actual = InstantConversions.toLocalDateTime(instant, converter);
        // then
        assertEquals(expected, actual);
    }

    @Test
    void toLocalDateTime_fromDate() {
        // given
        Instant instant = Instant.parse("2021-12-31T23:59:59Z");
        Date date = Date.from(instant);
        LocalDateTime expected = LocalDateTime.ofInstant(instant, ZoneOffset.UTC);
        // when
        LocalDateTime actual = InstantConversions.toLocalDateTime(date, converter);
        // then
        assertEquals(expected, actual);
    }

    @Test
    void toLocalDateTime_fromTimestamp() {
        // given
        Instant instant = Instant.parse("2020-06-15T12:30:45.123Z");
        java.sql.Timestamp timestamp = java.sql.Timestamp.from(instant);
        LocalDateTime expected = LocalDateTime.ofInstant(instant, ZoneOffset.UTC);
        // when
        LocalDateTime actual = InstantConversions.toLocalDateTime(timestamp, converter);
        // then
        assertEquals(expected, actual);
    }

    @Test
    void toLocalDateTime_fromCalendar() {
        // given
        Instant instant = Instant.parse("2019-07-04T08:15:30Z");
        Calendar calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        calendar.setTime(Date.from(instant));
        LocalDateTime expected = LocalDateTime.ofInstant(instant, ZoneOffset.UTC);
        // when
        LocalDateTime actual = InstantConversions.toLocalDateTime(calendar, converter);
        // then
        assertEquals(expected, actual);
    }

    @Test
    void toLocalDateTime_fromLongEpochMilli() {
        // given
        Instant instant = Instant.parse("2018-03-10T14:20:00Z");
        Long epochMilli = instant.toEpochMilli();
        LocalDateTime expected = LocalDateTime.ofInstant(instant, ZoneOffset.UTC);
        // when
        LocalDateTime actual = InstantConversions.toLocalDateTime(epochMilli, converter);
        // then
        assertEquals(expected, actual);
    }

    @Test
    void toLocalDateTime_fromString() {
        // given
        String isoString = "2017-11-05T09:45:30Z";
        Instant instant = Instant.parse(isoString);
        LocalDateTime expected = LocalDateTime.ofInstant(instant, ZoneOffset.UTC);
        // when
        LocalDateTime actual = InstantConversions.toLocalDateTime(isoString, converter);
        // then
        assertEquals(expected, actual);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("provideSuccessfulConversions")
    void toLocalDateTime_successful(Object from, LocalDateTime expected, String description) {
        // when
        LocalDateTime actual = InstantConversions.toLocalDateTime(from, converter);
        // then
        assertEquals(expected, actual, description);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("provideExceptionScenarios")
    void toLocalDateTime_exceptions(Object from, Class<? extends Throwable> expectedException, String description) {
        // when/then
        assertThrows(expectedException, () -> InstantConversions.toLocalDateTime(from, converter), description);
    }
}