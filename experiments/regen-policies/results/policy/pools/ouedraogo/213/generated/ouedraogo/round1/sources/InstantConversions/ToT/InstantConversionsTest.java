package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.InstantConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Before;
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

    private Converter converter;

    /**
     * Creates a {@link Converter} that uses the UTC zone and UTC {@link TimeZone}.
     * Using a fixed zone removes any variability caused by the machine's default
     * time‑zone or DST rules.
     */
    @Before
    public void setUp() {
        // Force the JVM default time‑zone to UTC for the duration of the tests.
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
        // Build a Converter with default options (which will now resolve to UTC).
        converter = new Converter(new ConverterOptions());
    }

    @Test
    public void testToMap() {
        Instant instant = Instant.parse("2023-03-25T12:34:56.123456789Z");
        Map<String, Object> map = InstantConversions.toMap(instant, converter);
        assertNotNull(map);
        assertEquals(1, map.size());
        assertTrue(map.containsKey(MapConversions.INSTANT));
        assertEquals(instant.toString(), map.get(MapConversions.INSTANT));
    }

    @Test
    public void testToZonedDateTime() {
        Instant instant = Instant.parse("2021-01-01T00:00:00Z");
        ZonedDateTime zdt = InstantConversions.toZonedDateTime(instant, converter);
        assertNotNull(zdt);
        // ConverterOptions default zone is UTC (set in setUp)
        assertEquals(ZoneId.of("UTC"), zdt.getZone());
        assertEquals(instant, zdt.toInstant());
    }

    @Test
    public void testToOffsetDateTime() {
        // Using an instant that falls on a non‑DST date simplifies the expected offset.
        Instant instant = Instant.parse("2022-01-15T08:30:00Z");
        OffsetDateTime odt = InstantConversions.toOffsetDateTime(instant, converter);
        assertNotNull(odt);
        // With UTC TimeZone the offset must be +00:00
        assertEquals(ZoneOffset.UTC, odt.getOffset());
        assertEquals(instant, odt.toInstant());
    }

    @Test
    public void testToLong() {
        Instant instant = Instant.now();
        long expected = instant.toEpochMilli();
        long actual = InstantConversions.toLong(instant, converter);
        assertEquals(expected, actual);
    }

    @Test
    public void testToDouble() {
        // Choose an instant with a non‑zero nanosecond component to verify fractional part.
        Instant instant = Instant.parse("2020-02-29T23:59:59.999999999Z");
        double actual = InstantConversions.toDouble(instant, converter);
        double expected = instant.getEpochSecond() + instant.getNano() / 1_000_000_000d;
        assertEquals(expected, actual, 1e-12);
    }

    @Test
    public void testToAtomicLong() {
        Instant instant = Instant.parse("1970-01-01T00:01:01Z");
        AtomicLong atomic = InstantConversions.toAtomicLong(instant, converter);
        assertNotNull(atomic);
        assertEquals(instant.toEpochMilli(), atomic.get());
    }

    @Test
    public void testToTimestamp() {
        Instant instant = Instant.now();
        Timestamp ts = InstantConversions.toTimestamp(instant, converter);
        assertNotNull(ts);
        assertEquals(Timestamp.from(instant), ts);
    }

    @Test
    public void testToSqlDate() {
        Instant instant = Instant.parse("1999-12-31T23:59:59Z");
        java.sql.Date sqlDate = InstantConversions.toSqlDate(instant, converter);
        assertNotNull(sqlDate);
        LocalDate expected = instant.atZone(ZoneId.of("UTC")).toLocalDate();
        assertEquals(java.sql.Date.valueOf(expected), sqlDate);
    }

    @Test
    public void testToDate() {
        Instant instant = Instant.parse("2005-05-05T05:05:05Z");
        Date date = InstantConversions.toDate(instant, converter);
        assertNotNull(date);
        assertEquals(instant.toEpochMilli(), date.getTime());
    }

    @Test
    public void testToCalendar() {
        Instant instant = Instant.parse("2010-10-10T10:10:10Z");
        Calendar calendar = InstantConversions.toCalendar(instant, converter);
        assertNotNull(calendar);
        assertEquals(instant.toEpochMilli(), calendar.getTimeInMillis());
        // The calendar should be in the UTC zone (as set in the ConverterOptions)
        assertEquals(TimeZone.getTimeZone("UTC"), calendar.getTimeZone());
    }

    @Test
    public void testToBigInteger() {
        Instant instant = Instant.parse("2022-07-04T12:34:56.123456789Z");
        BigInteger bi = InstantConversions.toBigInteger(instant, converter);
        assertNotNull(bi);
        BigInteger expected = BigInteger.valueOf(instant.getEpochSecond())
                .multiply(BigInteger.valueOf(1_000_000_000L))
                .add(BigInteger.valueOf(instant.getNano()));
        assertEquals(expected, bi);
    }

    @Test
    public void testToBigDecimal() {
        Instant instant = Instant.parse("2022-07-04T12:34:56.123456789Z");
        BigDecimal bd = InstantConversions.toBigDecimal(instant, converter);
        assertNotNull(bd);
        BigDecimal expected = BigDecimal.valueOf(instant.getEpochSecond())
                .add(BigDecimal.valueOf(instant.getNano(), 9)); // scale 9 = divide by 1e9
        assertEquals(0, expected.compareTo(bd));
    }

    @Test
    public void testToLocalDateTime() {
        Instant instant = Instant.parse("1995-12-17T03:24:00Z");
        LocalDateTime ldt = InstantConversions.toLocalDateTime(instant, converter);
        assertEquals(instant.atZone(ZoneId.of("UTC")).toLocalDateTime(), ldt);
    }

    @Test
    public void testToLocalDate() {
        Instant instant = Instant.parse("2000-01-01T00:00:00Z");
        LocalDate ld = InstantConversions.toLocalDate(instant, converter);
        assertEquals(instant.atZone(ZoneId.of("UTC")).toLocalDate(), ld);
    }

    @Test
    public void testToLocalTime() {
        Instant instant = Instant.parse("2000-01-01T15:45:30Z");
        LocalTime lt = InstantConversions.toLocalTime(instant, converter);
        assertEquals(instant.atZone(ZoneId.of("UTC")).toLocalTime(), lt);
    }

    // -------------------------------------------------------------------------
    // Edge‑case & error handling tests
    // -------------------------------------------------------------------------

    @Test(expected = NullPointerException.class)
    public void testToMap_NullInstant() {
        InstantConversions.toMap(null, converter);
    }

    @Test(expected = ClassCastException.class)
    public void testToZonedDateTime_WrongType() {
        InstantConversions.toZonedDateTime("not an instant", converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToLong_NullInstant() {
        InstantConversions.toLong(null, converter);
    }

    @Test(expected = ClassCastException.class)
    public void testToDouble_WrongType() {
        InstantConversions.toDouble(12345, converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToAtomicLong_NullInstant() {
        InstantConversions.toAtomicLong(null, converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToTimestamp_NullInstant() {
        InstantConversions.toTimestamp(null, converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToSqlDate_NullInstant() {
        InstantConversions.toSqlDate(null, converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToDate_NullInstant() {
        InstantConversions.toDate(null, converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToCalendar_NullInstant() {
        InstantConversions.toCalendar(null, converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToBigInteger_NullInstant() {
        InstantConversions.toBigInteger(null, converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToBigDecimal_NullInstant() {
        InstantConversions.toBigDecimal(null, converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToLocalDateTime_NullInstant() {
        InstantConversions.toLocalDateTime(null, converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToLocalDate_NullInstant() {
        InstantConversions.toLocalDate(null, converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToLocalTime_NullInstant() {
        InstantConversions.toLocalTime(null, converter);
    }
}
