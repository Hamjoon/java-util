package com.cedarsoftware.util;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.TemporalAccessor;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Stream;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.nio.CharBuffer;
import java.nio.ByteBuffer;
import java.util.UUID;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.params.provider.Arguments.arguments;

class Converter_convertToLocalDate_Test {

    private static Stream<Arguments> validConversionProvider() {
        return Stream.of(
                // Direct LocalDate – should be returned unchanged
                arguments(LocalDate.of(2023, 8, 15), LocalDate.of(2023, 8, 15),
                        "Pass a LocalDate instance; the method should return the same date unchanged."),
                // LocalDateTime – time part ignored
                arguments(LocalDateTime.of(2023, 8, 15, 10, 30, 45), LocalDate.of(2023, 8, 15),
                        "Pass a LocalDateTime; conversion should drop the time component."),
                // ZonedDateTime (UTC) – zone‑adjusted date
                arguments(ZonedDateTime.of(2023, 8, 15, 10, 30, 45, 0, ZoneId.of("UTC")), LocalDate.of(2023, 8, 15),
                        "Pass a ZonedDateTime; conversion should use the zone‑adjusted date."),
                // java.sql.Timestamp – extract date part
                arguments(Timestamp.valueOf("2023-08-15 10:30:45"), LocalDate.of(2023, 8, 15),
                        "Pass a java.sql.Timestamp; conversion should extract the date portion."),
                // java.util.Date created from an Instant
                arguments(Date.from(Instant.parse("2023-08-15T10:30:45Z")), LocalDate.of(2023, 8, 15),
                        "Pass a java.util.Date (via Instant); conversion should map the instant to a LocalDate."),
                // ISO‑8601 date string
                arguments(Instant.parse("2023-08-15T00:00:00Z"), LocalDate.of(2023, 8, 15),
                        "Pass an Instant representing midnight UTC; conversion should produce the corresponding LocalDate."),
                // Alternative format yyyy/MM/dd
                arguments("2023-08-15", LocalDate.of(2023, 8, 15),
                        "Pass an ISO‑8601 date string; the converter should parse it into a LocalDate."),
                arguments("2023/08/15", LocalDate.of(2023, 8, 15),
                        "Pass a date string in an alternative format that the converter recognises."),
                // Calendar set to a known UTC date
                arguments(createUtcCalendar(2023, 8, 15), LocalDate.of(2023, 8, 15),
                        "Pass a Calendar instance set to a known date; conversion should extract the date component."),
                // Numeric representation as BigInteger (YYYYMMDD)
                arguments(BigInteger.valueOf(20230815L), LocalDate.of(2023, 8, 15),
                        "Pass a numeric representation (YYYYMMDD) as BigInteger; the converter should interpret it as a date."),
                // Boundary dates – epoch instant
                arguments(Instant.ofEpochSecond(0), LocalDate.of(1970, 1, 1),
                        "Instant at the Unix epoch should map to the epoch LocalDate."),
                // Leap‑year date
                arguments(Instant.ofEpochSecond(-86400), LocalDate.of(1969, 12, 31),
                        "Instant one day before the epoch should convert to the preceding LocalDate."),
                // End‑of‑year date
                arguments(LocalDate.of(2020, 2, 29), LocalDate.of(2020, 2, 29),
                        "Leap‑year date must be preserved correctly."),
                arguments(LocalDate.of(2023, 12, 31), LocalDate.of(2023, 12, 31),
                        "End‑of‑year date conversion."),
                // Numeric edge – Integer YYYYMMDD
                arguments(Integer.valueOf(20230815), LocalDate.of(2023, 8, 15),
                        "Integer in YYYYMMDD format should be interpreted as a date."),
                // Numeric edge – Long YYYYMMDD
                arguments(Long.valueOf(20230815L), LocalDate.of(2023, 8, 15),
                        "Long in YYYYMMDD format should be interpreted as a date."),
                // Numeric edge – BigDecimal YYYYMMDD
                arguments(new BigDecimal("20230815"), LocalDate.of(2023, 8, 15),
                        "BigDecimal representing YYYYMMDD should convert to the same LocalDate."),
                // Numeric edge – Double whole number
                arguments(Double.valueOf(20230815.0), LocalDate.of(2023, 8, 15),
                        "Double with a whole‑number value in YYYYMMDD format should be accepted."),
                // String parsing – ISO‑8601 date‑time string
                arguments("2023-08-15T10:30:45", LocalDate.of(2023, 8, 15),
                        "ISO‑8601 date‑time string should be parsed and the date part returned."),
                // String parsing – slash‑separated date‑time
                arguments("2023/08/15 10:30", LocalDate.of(2023, 8, 15),
                        "Date‑time string with space and slash separator is recognised; time is ignored."),
                // String parsing – whitespace trimmed
                arguments(" 2023-08-15 ", LocalDate.of(2023, 8, 15),
                        "String with surrounding whitespace should be trimmed and parsed."),
                // Temporal with offset – OffsetDateTime
                arguments(OffsetDateTime.of(2023, 8, 15, 10, 30, 45, 0, ZoneOffset.ofHours(-5)),
                        LocalDate.of(2023, 8, 15),
                        "OffsetDateTime should be converted using its calendar date, ignoring the offset."),
                // Temporal with zone – Asia/Tokyo (same calendar day)
                arguments(ZonedDateTime.of(2023, 8, 15, 23, 30, 0, 0, ZoneId.of("Asia/Tokyo")),
                        LocalDate.of(2023, 8, 15),
                        "ZonedDateTime with a far‑east zone that stays on the same calendar day."),
                // Temporal with zone – America/Los_Angeles (same calendar day)
                arguments(ZonedDateTime.of(2023, 8, 15, 23, 30, 0, 0, ZoneId.of("America/Los_Angeles")),
                        LocalDate.of(2023, 8, 15),
                        "ZonedDateTime where the zone does not shift the date when converted.")
        );
    }

    private static Stream<Arguments> invalidConversionProvider() {
        return Stream.of(
                // Empty string
                arguments("", IllegalArgumentException.class,
                        "Empty string cannot be parsed to a date and should cause an IllegalArgumentException."),
                // Whitespace only
                arguments("   ", IllegalArgumentException.class,
                        "String containing only whitespace is not a valid date representation."),
                // Invalid month value
                arguments("2023-13-01", IllegalArgumentException.class,
                        "Month value 13 is out of range; conversion must fail."),
                // Non‑date text
                arguments("not-a-date", IllegalArgumentException.class,
                        "Completely non‑date text should trigger an IllegalArgumentException."),
                // Boolean value
                arguments(Boolean.TRUE, IllegalArgumentException.class,
                        "Boolean values are not convertible to LocalDate."),
                // Empty collection
                arguments(Collections.emptyList(), IllegalArgumentException.class,
                        "Collections are not supported as a source type for LocalDate conversion."),
                // Short does not contain enough digits
                arguments(Short.valueOf((short) 2023), IllegalArgumentException.class,
                        "Short does not contain enough digits for a full date; conversion must fail."),
                // Day‑first format (unsupported)
                arguments("15-08-2023", IllegalArgumentException.class,
                        "Day‑first format is not part of the default supported patterns; conversion should fail."),
                // OffsetTime lacks a date component
                arguments(OffsetTime.of(10, 30, 45, 0, ZoneOffset.UTC), IllegalArgumentException.class,
                        "OffsetTime lacks a calendar date; conversion must fail."),
                // CharBuffer (unsupported source type)
                arguments(CharBuffer.wrap("2023-08-15"), IllegalArgumentException.class,
                        "CharBuffer is not a supported source type for LocalDate conversion."),
                // ByteBuffer (unsupported source type)
                arguments(ByteBuffer.wrap("2023-08-15".getBytes()), IllegalArgumentException.class,
                        "ByteBuffer containing a date string is not directly convertible."),
                // UUID (unsupported)
                arguments(UUID.randomUUID(), IllegalArgumentException.class,
                        "UUID objects have no logical mapping to a date."),
                // Generic Map (unsupported for LocalDate)
                arguments(new HashMap<>(), IllegalArgumentException.class,
                        "Map instances are not convertible to LocalDate."),
                // LocalTime (no date)
                arguments(LocalTime.of(10, 30, 45), IllegalArgumentException.class,
                        "LocalTime lacks a calendar date; conversion to LocalDate should fail."),
                // MonthDay (no year)
                arguments(MonthDay.of(8, 15), IllegalArgumentException.class,
                        "MonthDay has no year component; conversion to LocalDate should be rejected."),
                // Month enum
                arguments(Month.AUGUST, IllegalArgumentException.class,
                        "Month enum does not contain day or year information; conversion must fail."),
                // Year (no month/day)
                arguments(Year.of(2023), IllegalArgumentException.class,
                        "Year alone cannot be mapped to a specific LocalDate."),
                // Duration (no date)
                arguments(Duration.ofHours(5), IllegalArgumentException.class,
                        "Duration is a time‑based amount without a date; conversion is unsupported."),
                // Period (no concrete date)
                arguments(Period.ofMonths(3), IllegalArgumentException.class,
                        "Period represents a date‑based amount but not a concrete date; conversion should fail."),
                // BigDecimal with fractional part
                arguments(new BigDecimal("20230815.5"), IllegalArgumentException.class,
                        "BigDecimal with a fractional part cannot be interpreted as YYYYMMDD."),
                // Double with fractional part
                arguments(Double.valueOf(20230815.5), IllegalArgumentException.class,
                        "Double containing a non‑integral value should be rejected."),
                // Negative integer representation
                arguments(Integer.valueOf(-20230815), IllegalArgumentException.class,
                        "Negative numeric representation does not correspond to a valid date."),
                // Negative long representation
                arguments(Long.valueOf(-20230815L), IllegalArgumentException.class,
                        "Negative long value should cause conversion failure."),
                // Integer with too few digits
                arguments(Integer.valueOf(20231), IllegalArgumentException.class,
                        "Integer with too few digits (YYYYMMDD requires 8 digits) cannot be parsed."),
                // String with non‑numeric trailing characters
                arguments("20230815abc", IllegalArgumentException.class,
                        "String containing non‑numeric characters after a valid date pattern is invalid."),
                // String with incorrect length (7 digits)
                arguments("2023081", IllegalArgumentException.class,
                        "String with incorrect length (7 digits) does not match any supported date pattern."),
                // Plain Object
                arguments(new Object(), IllegalArgumentException.class,
                        "Plain Object instances have no conversion rule to LocalDate."),
                // StringBuilder (unsupported)
                arguments(new StringBuilder("2023-08-15"), IllegalArgumentException.class,
                        "StringBuilder is not a recognized source type, even if it contains a valid date string."),
                // AtomicReference (unsupported)
                arguments(new AtomicReference<>(LocalDate.now()), IllegalArgumentException.class,
                        "AtomicReference is not part of the conversion map for LocalDate."),
                // ZoneId (unsupported)
                arguments(ZoneId.of("UTC"), IllegalArgumentException.class,
                        "ZoneId represents a time‑zone identifier, not a date; conversion should fail."),
                // Optional (unsupported)
                arguments(Optional.of(LocalDate.now()), IllegalArgumentException.class,
                        "Optional wrapper is not automatically unwrapped for conversion."),
                // Invalid calendar dates
                arguments("2023-02-30", IllegalArgumentException.class,
                        "February 30th does not exist; parsing should raise an exception."),
                arguments("2023-02-29", IllegalArgumentException.class,
                        "2023 is not a leap year; February 29th is invalid."),
                arguments("2023-00-10", IllegalArgumentException.class,
                        "Month value 00 is out of range; conversion must fail."),
                // Incomplete ISO‑8601 datetime
                arguments("2023-08-15T", IllegalArgumentException.class,
                        "Incomplete ISO‑8601 datetime string should not be parsed as a date."),
                arguments("2023-08-15 10:30:45", IllegalArgumentException.class,
                        "Space‑separated datetime format is not among the supported patterns; conversion should fail."),
                arguments("20230815T101530", IllegalArgumentException.class,
                        "Compact datetime string with a 'T' separator is unsupported for date‑only conversion.")
        );
    }

    /**
     * Creates a {@link Calendar} set to the given year/month/day in UTC.
     *
     * @param year  the year
     * @param month the month (1‑based, e.g. 1 = January)
     * @param day   the day of month
     * @return a Calendar instance representing the specified date at 00:00:00 UTC
     */
    private static Calendar createUtcCalendar(int year, int month, int day) {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.clear();
        cal.set(year, month - 1, day);
        return cal;
    }

    // -------------------------------------------------------------------------
    // The following tests exercise the real Converter implementation.
    // -------------------------------------------------------------------------

    @Test
    void shouldConvertNullToNull() {
        assertNull(Converter.convertToLocalDate(null));
    }

    @Test
    void shouldConvertJavaUtilDate() {
        // 1970‑01‑01T00:00:00Z
        Date date = new Date(0L);
        LocalDate expected = LocalDate.of(1970, 1, 1);
        assertEquals(expected, Converter.convertToLocalDate(date));
    }

    @Test
    void shouldConvertSqlTimestamp() {
        Timestamp ts = Timestamp.valueOf("2023-05-10 12:34:56.123456789");
        LocalDate expected = LocalDate.of(2023, 5, 10);
        assertEquals(expected, Converter.convertToLocalDate(ts));
    }

    @Test
    void shouldConvertLocalDateTime() {
        LocalDateTime ldt = LocalDateTime.of(2022, 12, 31, 23, 59, 59);
        LocalDate expected = LocalDate.of(2022, 12, 31);
        assertEquals(expected, Converter.convertToLocalDate(ldt));
    }

    @Test
    void shouldConvertZonedDateTime() {
        ZonedDateTime zdt = ZonedDateTime.of(2021, 1, 2, 3, 4, 5, 0, ZoneId.of("UTC"));
        LocalDate expected = LocalDate.of(2021, 1, 2);
        assertEquals(expected, Converter.convertToLocalDate(zdt));
    }

    @Test
    void shouldConvertInstant() {
        Instant instant = Instant.parse("2020-06-15T10:15:30Z");
        LocalDate expected = LocalDate.of(2020, 6, 15);
        assertEquals(expected, Converter.convertToLocalDate(instant));
    }

    @Test
    void shouldConvertCalendar() {
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        // epoch
        cal.setTimeInMillis(0L);
        LocalDate expected = LocalDate.of(1970, 1, 1);
        assertEquals(expected, Converter.convertToLocalDate(cal));
    }

    @Test
    void shouldConvertMapWithTimeKey() {
        Map<String, Object> map = new HashMap<>();
        // epoch milliseconds
        map.put("time", 0L);
        LocalDate expected = LocalDate.of(1970, 1, 1);
        assertEquals(expected, Converter.convertToLocalDate(map));
    }

    @Test
    void shouldConvertIsoString() {
        String iso = "2022-08-20";
        LocalDate expected = LocalDate.of(2022, 8, 20);
        assertEquals(expected, Converter.convertToLocalDate(iso));
    }

    @Test
    void shouldConvertLongEpochMilli() {
        // 2022-01-01T00:00:00Z
        Long epochMilli = 1_640_995_200_000L;
        LocalDate expected = LocalDate.of(2022, 1, 1);
        assertEquals(expected, Converter.convertToLocalDate(epochMilli));
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("validConversionProvider")
    void shouldConvertValidInputs(Object fromInstance, LocalDate expected, String description) {
        assertEquals(expected, Converter.convertToLocalDate(fromInstance), description);
    }

    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("invalidConversionProvider")
    void shouldThrowForInvalidInputs(Object fromInstance, Class<? extends Throwable> expectedException, String description) {
        assertThrows(expectedException, () -> Converter.convertToLocalDate(fromInstance), description);
    }
}