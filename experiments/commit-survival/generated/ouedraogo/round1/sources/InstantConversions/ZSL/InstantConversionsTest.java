package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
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

import static org.junit.Assert.*;

public class InstantConversionsTest {

    /**
     * Helper that creates a {@link Converter} whose {@link ConverterOptions}
     * use UTC for both {@link ZoneId} and {@link TimeZone}.  The library
     * does not expose the mutator methods for {@code ConverterOptions},
     * but the default constructor picks up the JVM defaults.  By forcing the
     * JVM defaults to UTC we get a deterministic conversion environment.
     */
    private static Converter utcConverter() {
        // Force JVM defaults to UTC for deterministic behaviour.
        TimeZone utcTz = TimeZone.getTimeZone("UTC");
        TimeZone.setDefault(utcTz);
        // The default ZoneId is derived from the default TimeZone.
        // Create a Converter with a freshly‑constructed options instance.
        return new Converter(new ConverterOptions());
    }

    @Test
    public void testToMap() {
        Instant instant = Instant.ofEpochSecond(1_600_000_000L, 123_456_789);
        Converter converter = utcConverter();

        Map<String, Object> map = InstantConversions.toMap(instant, converter);
        assertTrue(map instanceof CompactLinkedMap);
        assertEquals(1_600_000_000L, map.get("seconds"));
        assertEquals(123_456_789, map.get("nanos"));
    }

    @Test
    public void testToZonedDateTime() {
        Instant instant = Instant.parse("2023-03-15T12:34:56.789Z");
        Converter converter = utcConverter();

        ZonedDateTime zdt = InstantConversions.toZonedDateTime(instant, converter);
        assertEquals(ZoneId.of("UTC"), zdt.getZone());
        assertEquals(2023, zdt.getYear());
        assertEquals(3, zdt.getMonthValue());
        assertEquals(15, zdt.getDayOfMonth());
        assertEquals(12, zdt.getHour());
        assertEquals(34, zdt.getMinute());
        assertEquals(56, zdt.getSecond());
        assertEquals(789_000_000, zdt.getNano());
    }

    @Test
    public void testToOffsetDateTime() {
        // Pick an instant that falls on a date where UTC offset is zero.
        Instant instant = Instant.parse("2022-01-01T00:00:00Z");
        Converter converter = utcConverter();

        OffsetDateTime odt = InstantConversions.toOffsetDateTime(instant, converter);
        assertEquals(ZoneOffset.UTC, odt.getOffset());
        assertEquals(2022, odt.getYear());
        assertEquals(1, odt.getMonthValue());
        assertEquals(1, odt.getDayOfMonth());
        assertEquals(0, odt.getHour());
        assertEquals(0, odt.getMinute());
        assertEquals(0, odt.getSecond());
        assertEquals(0, odt.getNano());
    }

    @Test
    public void testToLong() {
        Instant instant = Instant.ofEpochMilli(1_617_283_945_123L);
        Converter converter = utcConverter();

        long epochMilli = InstantConversions.toLong(instant, converter);
        assertEquals(1_617_283_945_123L, epochMilli);
    }

    @Test
    public void testToDouble() {
        Instant instant = Instant.ofEpochSecond(1_600_000_000L, 500_000_000);
        Converter converter = utcConverter();

        double d = InstantConversions.toDouble(instant, converter);
        // Expected: 1_600_000_000 + 0.5 = 1_600_000_000.5
        assertEquals(1_600_000_000.5, d, 0.0);
    }

    @Test
    public void testToAtomicLong() {
        Instant instant = Instant.ofEpochMilli(9_999L);
        Converter converter = utcConverter();

        AtomicLong atomic = InstantConversions.toAtomicLong(instant, converter);
        assertEquals(9_999L, atomic.get());
    }

    @Test
    public void testToTimestamp() {
        Instant instant = Instant.parse("2021-12-31T23:59:59.123Z");
        Converter converter = utcConverter();

        Timestamp ts = InstantConversions.toTimestamp(instant, converter);
        assertEquals(Timestamp.from(instant), ts);
    }

    @Test
    public void testToSqlDate() {
        Instant instant = Instant.ofEpochMilli(0L); // epoch start
        Converter converter = utcConverter();

        java.sql.Date sqlDate = InstantConversions.toSqlDate(instant, converter);
        assertEquals(0L, sqlDate.getTime());
    }

    @Test
    public void testToDate() {
        Instant instant = Instant.ofEpochMilli(42L);
        Converter converter = utcConverter();

        Date date = InstantConversions.toDate(instant, converter);
        assertEquals(42L, date.getTime());
    }

    @Test
    public void testToCalendar() {
        Instant instant = Instant.ofEpochMilli(1_600_000_000_000L);
        Converter converter = utcConverter();

        Calendar cal = InstantConversions.toCalendar(instant, converter);
        assertEquals(TimeZone.getDefault().getID(), cal.getTimeZone().getID());
        assertEquals(1_600_000_000_000L, cal.getTimeInMillis());
    }

    @Test
    public void testToBigInteger() {
        Instant instant = Instant.ofEpochSecond(2L, 250_000_000);
        Converter converter = utcConverter();

        BigInteger bi = InstantConversions.toBigInteger(instant, converter);
        BigInteger expected = BigInteger.valueOf(2L).multiply(BigInteger.valueOf(1_000_000_000L))
                .add(BigInteger.valueOf(250_000_000L));
        assertEquals(expected, bi);
    }

    @Test
    public void testToBigDecimal() {
        Instant instant = Instant.ofEpochSecond(3L, 333_333_333);
        Converter converter = utcConverter();

        BigDecimal bd = InstantConversions.toBigDecimal(instant, converter);
        // The BigDecimal should represent seconds + nanos/1_000_000_000
        BigDecimal expected = new BigDecimal("3.333333333");
        assertEquals(0, expected.compareTo(bd));
    }

    @Test
    public void testToLocalDateTime() {
        Instant instant = Instant.parse("2023-07-01T10:15:30.123456789Z");
        Converter converter = utcConverter();

        LocalDateTime ldt = InstantConversions.toLocalDateTime(instant, converter);
        assertEquals(LocalDateTime.of(2023, 7, 1, 10, 15, 30, 123_456_789), ldt);
    }

    @Test
    public void testToLocalDate() {
        Instant instant = Instant.parse("2020-02-29T00:00:00Z");
        Converter converter = utcConverter();

        LocalDate ld = InstantConversions.toLocalDate(instant, converter);
        assertEquals(LocalDate.of(2020, 2, 29), ld);
    }

    @Test
    public void testToLocalTime() {
        Instant instant = Instant.parse("2021-01-01T23:59:59.999999999Z");
        Converter converter = utcConverter();

        LocalTime lt = InstantConversions.toLocalTime(instant, converter);
        assertEquals(LocalTime.of(23, 59, 59, 999_999_999), lt);
    }
}
