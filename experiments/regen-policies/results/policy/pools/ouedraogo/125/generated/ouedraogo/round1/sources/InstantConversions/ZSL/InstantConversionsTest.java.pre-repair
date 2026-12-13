package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import org.junit.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.util.Calendar;
import java.util.Date;
import java.util.Map;
import java.util.TimeZone;
import java.util.concurrent.atomic.AtomicLong;

import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.junit.Assert.*;

public class InstantConversionsTest {

    /**
     * Helper creates a Converter that uses UTC for both ZoneId and TimeZone.
     */
    private static Converter createUtcConverter() {
        // The real ConverterOptions class is not shown; we assume it has a default constructor
        // and setters for zoneId and timeZone.
        ConverterOptions options = new ConverterOptions();
        // Set the zone to UTC
        options.setZoneId(ZoneId.of("UTC"));
        // Set the time zone to UTC as well
        options.setTimeZone(TimeZone.getTimeZone("UTC"));
        return new Converter(options);
    }

    @Test
    public void testToMap() {
        Instant instant = Instant.parse("2023-03-25T10:15:30.123456789Z");
        Converter converter = createUtcConverter();

        Map<String, Object> map = InstantConversions.toMap(instant, converter);

        assertNotNull(map);
        assertEquals(2, map.size());
        assertTrue(map.containsKey("seconds"));
        assertTrue(map.containsKey("nanos"));
        assertEquals(instant.getEpochSecond(), map.get("seconds"));
        assertEquals(instant.getNano(), map.get("nanos"));
    }

    @Test
    public void testToZonedDateTime_Utc() {
        Instant instant = Instant.parse("2022-12-31T23:59:59Z");
        Converter converter = createUtcConverter();

        ZonedDateTime zdt = InstantConversions.toZonedDateTime(instant, converter);

        assertEquals(ZoneId.of("UTC"), zdt.getZone());
        assertEquals(instant, zdt.toInstant());
    }

    @Test
    public void testToOffsetDateTime_Utc() {
        Instant instant = Instant.parse("2021-06-15T08:30:45.500Z");
        Converter converter = createUtcConverter();

        OffsetDateTime odt = InstantConversions.toOffsetDateTime(instant, converter);

        // UTC offset is +00:00
        assertEquals(ZoneOffset.UTC, odt.getOffset());
        assertEquals(instant, odt.toInstant());
    }

    @Test
    public void testToLong() {
        Instant instant = Instant.ofEpochMilli(1_600_000_000_123L);
        Converter converter = createUtcConverter();

        long epochMilli = InstantConversions.toLong(instant, converter);
        assertEquals(1_600_000_000_123L, epochMilli);
    }

    @Test
    public void testToDouble() {
        // 123 seconds + 456,789,123 nanoseconds = 123.456789123 seconds
        Instant instant = Instant.ofEpochSecond(123, 456_789_123);
        Converter converter = createUtcConverter();

        double d = InstantConversions.toDouble(instant, converter);
        double expected = 123.456789123;
        assertEquals(expected, d, 1e-12);
    }

    @Test
    public void testToAtomicLong() {
        Instant instant = Instant.ofEpochMilli(987_654_321L);
        Converter converter = createUtcConverter();

        AtomicLong atomic = InstantConversions.toAtomicLong(instant, converter);
        assertEquals(987_654_321L, atomic.get());
    }

    @Test
    public void testToTimestamp() {
        Instant instant = Instant.parse("2020-01-01T00:00:00.999Z");
        Converter converter = createUtcConverter();

        Timestamp ts = InstantConversions.toTimestamp(instant, converter);
        assertEquals(Timestamp.from(instant), ts);
    }

    @Test
    public void testToSqlDate() {
        Instant instant = Instant.ofEpochMilli(1_610_000_000_000L);
        Converter converter = createUtcConverter();

        java.sql.Date sqlDate = InstantConversions.toSqlDate(instant, converter);
        assertEquals(instant.toEpochMilli(), sqlDate.getTime());
    }

    @Test
    public void testToDate() {
        Instant instant = Instant.ofEpochMilli(2_200_000_000L);
        Converter converter = createUtcConverter();

        Date date = InstantConversions.toDate(instant, converter);
        assertEquals(instant.toEpochMilli(), date.getTime());
    }

    @Test
    public void testToCalendar() {
        Instant instant = Instant.ofEpochMilli(3_300_000_000L);
        Converter converter = createUtcConverter();

        Calendar cal = InstantConversions.toCalendar(instant, converter);
        assertEquals(instant.toEpochMilli(), cal.getTimeInMillis());
        // Calendar should use the UTC time zone from the options
        assertEquals(TimeZone.getTimeZone("UTC"), cal.getTimeZone());
    }

    @Test
    public void testToBigInteger() {
        // 5 seconds and 250,000,001 nanoseconds => 5_000_000_000 + 250_000_001 = 5_250_000_001
        Instant instant = Instant.ofEpochSecond(5, 250_000_001);
        Converter converter = createUtcConverter();

        BigInteger bi = InstantConversions.toBigInteger(instant, converter);
        BigInteger expected = BigInteger.valueOf(5).multiply(BigInteger.valueOf(1_000_000_000L))
                .add(BigInteger.valueOf(250_000_001));
        assertEquals(expected, bi);
    }

    @Test
    public void testToBigDecimal() {
        // 7 seconds and 123,456,789 nanoseconds => 7.123456789
        Instant instant = Instant.ofEpochSecond(7, 123_456_789);
        Converter converter = createUtcConverter();

        BigDecimal bd = InstantConversions.toBigDecimal(instant, converter);
        BigDecimal expected = new BigDecimal("7.123456789");
        // Using compareTo to ignore scale differences
        assertEquals(0, bd.compareTo(expected));
    }

    @Test
    public void testLocalDateTimeAndDateAndTime() {
        Instant instant = Instant.parse("2024-02-29T15:45:30.250Z"); // Leap day
        Converter converter = createUtcConverter();

        ZonedDateTime expectedZdt = instant.atZone(ZoneId.of("UTC"));
        LocalDateTime ldt = InstantConversions.toLocalDateTime(instant, converter);
        LocalDate ld = InstantConversions.toLocalDate(instant, converter);
        LocalTime lt = InstantConversions.toLocalTime(instant, converter);

        assertEquals(expectedZdt.toLocalDateTime(), ldt);
        assertEquals(expectedZdt.toLocalDate(), ld);
        assertEquals(expectedZdt.toLocalTime(), lt);
    }

    @Test
    public void testNegativeInstantConversions() {
        // Instant before epoch: -10 seconds and 500,000,000 nanoseconds (i.e. -9.5 seconds)
        Instant instant = Instant.ofEpochSecond(-10, 500_000_000);
        Converter converter = createUtcConverter();

        // Map
        Map<String, Object> map = InstantConversions.toMap(instant, converter);
        assertEquals(-10L, map.get("seconds"));
        assertEquals(500_000_000, map.get("nanos"));

        // ZonedDateTime
        ZonedDateTime zdt = InstantConversions.toZonedDateTime(instant, converter);
        assertEquals(instant, zdt.toInstant());

        // OffsetDateTime
        OffsetDateTime odt = InstantConversions.toOffsetDateTime(instant, converter);
        assertEquals(instant, odt.toInstant());

        // Long (epoch milli)
        long epochMilli = InstantConversions.toLong(instant, converter);
        assertEquals(-9_500L, epochMilli);

        // Double
        double d = InstantConversions.toDouble(instant, converter);
        assertEquals(-9.5, d, 1e-12);

        // BigInteger (nanoseconds)
        BigInteger bi = InstantConversions.toBigInteger(instant, converter);
        BigInteger expectedBi = BigInteger.valueOf(-10).multiply(BigInteger.valueOf(1_000_000_000L))
                .add(BigInteger.valueOf(500_000_000));
        assertEquals(expectedBi, bi);
    }
}
