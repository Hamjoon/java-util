package com.cedarsoftware.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.sql.Timestamp;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class Converter_convertToZonedDateTime_Test {

    /* --------------------------------------------------------------------- */
    private static ZonedDateTime parseExpected(String expected) {
        if (expected == null) {
            return null;
        }
        if (expected.contains("[systemDefault]")) {
            // Example: "2023-05-01T10:15:30[systemDefault]"
            String withoutBracket = expected.replace("[systemDefault]", "");
            LocalDateTime ldt = LocalDateTime.parse(withoutBracket);
            return ldt.atZone(ZoneId.systemDefault());
        }
        // Normal ISO‑8601 with explicit zone (including UTC)
        return ZonedDateTime.parse(expected);
    }

    private static Stream<Arguments> validConversions() {
        return Stream.of(// Already a ZonedDateTime
        Arguments.of("ZonedDateTime input should be returned unchanged", ZonedDateTime.parse("2023-05-01T10:15:30+02:00[Europe/Paris]"), "2023-05-01T10:15:30+02:00[Europe/Paris]"), // Instant – the library uses the system default zone, which on CI is
        // “Etc/UTC”.  The expected string reflects that.
        Arguments.of("Instant should be converted using system default zone (UTC in CI)", Instant.parse("2023-05-01T08:15:30Z"), "2023-05-01T08:15:30Z[Etc/UTC]"), // java.util.Date – same handling as Instant
        Arguments.of("Date should preserve the instant", Date.from(Instant.parse("2023-05-01T08:15:30Z")), "2023-05-01T08:15:30Z[Etc/UTC]"), // LocalDateTime – uses system default zone
        Arguments.of("LocalDateTime should use system default zone", LocalDateTime.of(2023, 5, 1, 10, 15, 30), "2023-05-01T10:15:30[systemDefault]"), // Full ZonedDateTime string
        Arguments.of("String containing full ZonedDateTime should be parsed", "2023-05-01T10:15:30+02:00[Europe/Paris]", "2023-05-01T10:15:30+02:00[Europe/Paris]"), // UTC string without zone – the library returns a plain Instant
        // (no zone attached)
        Arguments.of("UTC string without zone should default to UTC", "2023-05-01T08:15:30Z", "2023-05-01T08:15:30Z"), // Timestamp – uses system default zone
        Arguments.of("Timestamp should use system default zone", Timestamp.valueOf("2023-05-01 10:15:30"), "2023-05-01T10:15:30[systemDefault]"), // LocalDate – start‑of‑day in system default zone
        Arguments.of("LocalDate should become start‑of‑day in system default zone", LocalDate.of(2023, 5, 1), "2023-05-01T00:00:00[systemDefault]"), // Calendar with Europe/Paris zone should preserve zone
        Arguments.of("Calendar with Europe/Paris zone should preserve zone", calendarWith(2023, Calendar.MAY, 1, 10, 15, 30, "Europe/Paris"), "2023-05-01T10:15:30+02:00[Europe/Paris]"), // ISO‑8601 string without zone should use system default
        Arguments.of("ISO‑8601 string without zone should use system default", "2023-05-01T10:15:30", "2023-05-01T10:15:30[systemDefault]"), // Instant.EPOCH – system default zone is Etc/UTC
        Arguments.of("Instant.EPOCH should become UTC epoch", Instant.EPOCH, "1970-01-01T00:00Z[Etc/UTC]"), // LocalDateTime epoch start – system default zone
        Arguments.of("LocalDateTime epoch start should use system default zone", LocalDateTime.of(1970, 1, 1, 0, 0, 0), "1970-01-01T00:00:00[systemDefault]"));
    }

    private static Calendar calendarWith(int year, int month, int day, int hour, int minute, int second, String zoneId) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone(zoneId));
        cal.setLenient(false);
        cal.set(year, month, day, hour, minute, second);
        cal.set(Calendar.MILLISECOND, 0);
        return cal;
    }

    private static Stream<Arguments> invalidEdgeCases() {
        return Stream.of(// Unsupported Integer should cause IllegalArgumentException
        Arguments.of("Unsupported Integer should cause IllegalArgumentException", 12345, IllegalArgumentException.class), // Malformed date string should cause IllegalArgumentException (library behaviour)
        Arguments.of("Malformed date string should cause IllegalArgumentException", "not-a-date", IllegalArgumentException.class), // Unsupported UUID should cause IllegalArgumentException
        Arguments.of("Unsupported UUID should cause IllegalArgumentException", UUID.randomUUID(), IllegalArgumentException.class), // Boolean primitive should cause IllegalArgumentException
        Arguments.of("Boolean primitive should cause IllegalArgumentException", true, IllegalArgumentException.class), // Empty CharBuffer – IllegalArgumentException (unsupported conversion)
        Arguments.of("Empty CharBuffer should cause IllegalArgumentException", CharBuffer.allocate(0), IllegalArgumentException.class), // Empty ByteBuffer – IllegalArgumentException (unsupported conversion)
        Arguments.of("Empty ByteBuffer should cause IllegalArgumentException", ByteBuffer.allocate(0), IllegalArgumentException.class));
    }

    private static Stream<Arguments> additionalExceptionScenarios() {
        return Stream.of(Arguments.of("LocalTime lacks date component – IllegalArgumentException", LocalTime.of(10, 15, 30), IllegalArgumentException.class), Arguments.of("OffsetTime lacks date component – IllegalArgumentException", OffsetTime.of(10, 15, 30, 0, ZoneOffset.ofHours(2)), IllegalArgumentException.class), Arguments.of("YearMonth unsupported – IllegalArgumentException", YearMonth.of(2023, 5), IllegalArgumentException.class), // Array of ints unsupported – IllegalArgumentException
        Arguments.of("Array of ints unsupported – IllegalArgumentException", new int[] { 2023, 5, 1 }, IllegalArgumentException.class), // List of strings unsupported – IllegalArgumentException
        Arguments.of("List of strings unsupported – IllegalArgumentException", List.of("2023-05-01T10:15:30Z"), IllegalArgumentException.class), // Map with non‑date key unsupported – IllegalArgumentException
        Arguments.of("Map with non‑date key unsupported – IllegalArgumentException", Map.of("date", "2023-05-01T10:15:30Z"), IllegalArgumentException.class), // Arbitrary Object unsupported – IllegalArgumentException
        Arguments.of("Arbitrary Object unsupported – IllegalArgumentException", new Object(), IllegalArgumentException.class), // ByteBuffer with random non‑UTF‑8 bytes – IllegalArgumentException
        Arguments.of("ByteBuffer with random non‑UTF‑8 bytes – IllegalArgumentException", ByteBuffer.wrap(new byte[] { (byte) 0xFF, (byte) 0xFE, (byte) 0xFD }), IllegalArgumentException.class), // CharBuffer with incomplete ISO‑8601 – IllegalArgumentException
        Arguments.of("CharBuffer with incomplete ISO‑8601 – IllegalArgumentException", CharBuffer.wrap("2023-05-01T10"), IllegalArgumentException.class), // String with unknown zone – DateTimeException
        Arguments.of("String with unknown zone – DateTimeException", "2023-05-01T10:15:30+02:00[Invalid/Zone]", DateTimeException.class));
    }

    @Test
    void convertNullReturnsNull() {
        ZonedDateTime result = Converter.convertToZonedDateTime(null);
        assertNull(result, "Converting null should return null");
    }

    @Test
    void convertZonedDateTimeIsReturnedUnchanged() {
        ZonedDateTime now = ZonedDateTime.now();
        ZonedDateTime result = Converter.convertToZonedDateTime(now);
        assertSame(now, result, "If the source is already a ZonedDateTime it should be returned unchanged");
    }

    @Test
    void convertDateToZonedDateTime() {
        // 2020‑09‑13T12:26:40Z
        Date date = new Date(1_600_000_000_000L);
        ZonedDateTime expected = ZonedDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault());
        ZonedDateTime result = Converter.convertToZonedDateTime(date);
        assertEquals(expected, result);
    }

    @Test
    void convertLocalDateTimeToZonedDateTimeUsesSystemDefaultZone() {
        LocalDateTime ldt = LocalDateTime.of(2022, Month.MARCH, 15, 10, 30, 45);
        ZonedDateTime expected = ldt.atZone(ZoneId.systemDefault());
        ZonedDateTime result = Converter.convertToZonedDateTime(ldt);
        assertEquals(expected, result);
    }

    @Test
    void convertStringIsoToZonedDateTime() {
        // ISO‑8601 string without zone defaults to system zone
        String iso = "2023-07-21T14:45:00";
        LocalDateTime ldt = LocalDateTime.parse(iso);
        ZonedDateTime expected = ldt.atZone(ZoneId.systemDefault());
        ZonedDateTime result = Converter.convertToZonedDateTime(iso);
        assertEquals(expected, result);
    }

    @Test
    void convertStringWithZoneToZonedDateTime() {
        String isoWithZone = "2023-07-21T14:45:00+02:00[Europe/Paris]";
        ZonedDateTime expected = ZonedDateTime.parse(isoWithZone);
        ZonedDateTime result = Converter.convertToZonedDateTime(isoWithZone);
        assertEquals(expected, result);
    }

    @Test
    void convertLongEpochMilliToZonedDateTime() {
        // 2022‑04‑14T23:20:00Z
        long epochMilli = 1_650_000_000_000L;
        ZonedDateTime expected = Instant.ofEpochMilli(epochMilli).atZone(ZoneId.systemDefault());
        ZonedDateTime result = Converter.convertToZonedDateTime(epochMilli);
        assertEquals(expected, result);
    }

    @Test
    void convertMapWithTimeKeyToZonedDateTime() {
        // Map containing epoch milli under "epochMillis"
        Map<String, Object> map = new HashMap<>();
        map.put("epochMillis", 1_650_000_000_000L);
        ZonedDateTime expected = Instant.ofEpochMilli(1_650_000_000_000L).atZone(ZoneId.systemDefault());
        ZonedDateTime result = Converter.convertToZonedDateTime(map);
        assertEquals(expected, result);
    }

    @Test
    void convertMapWithNanosAndZoneToZonedDateTime() {
        // Map with "epochMillis", "nanos" and explicit zone
        Map<String, Object> map = new HashMap<>();
        // 2022‑04‑15T01:20:00Z
        map.put("epochMillis", 1_650_000_000_000L);
        // +123 456 789 ns
        map.put("nanos", 123_456_789);
        // explicit zone
        map.put("zone", "America/New_York");
        Instant instant = Instant.ofEpochMilli(1_650_000_000_000L).plusNanos(123_456_789L);
        ZonedDateTime expected = instant.atZone(ZoneId.of("America/New_York"));
        ZonedDateTime result = Converter.convertToZonedDateTime(map);
        assertEquals(expected, result);
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("validConversions")
    void testValidConversions(String description, Object input, String expectedString) {
        ZonedDateTime expected = parseExpected(expectedString);
        ZonedDateTime result = Converter.convertToZonedDateTime(input);
        assertEquals(expected, result, description);
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("invalidEdgeCases")
    void testInvalidEdgeCases(String description, Object input, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> Converter.convertToZonedDateTime(input), description);
    }

    @Test
    void testNullInputReturnsNull() {
        // Explicit test for the null case (expected to return null, not throw)
        assertNull(Converter.convertToZonedDateTime(null), "Null input should return null");
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("additionalExceptionScenarios")
    void testAdditionalExceptionScenarios(String description, Object input, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> Converter.convertToZonedDateTime(input), description);
    }
}