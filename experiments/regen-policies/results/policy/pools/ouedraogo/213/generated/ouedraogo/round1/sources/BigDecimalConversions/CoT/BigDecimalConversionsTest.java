package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;
import java.util.UUID;

import static org.junit.Assert.*;

public class BigDecimalConversionsTest {

    /** Helper to build a Converter with default options (system zone / time‑zone). */
    private static Converter defaultConverter() {
        return new Converter(new ConverterOptions());
    }

    /* -------------------------------------------------------------
     *  List of package‑private static methods (treated as “public” for
     *  testing because the test class lives in the same package)
     * -------------------------------------------------------------
     *
     * static Calendar toCalendar(Object from, Converter converter)
     * static Instant   toInstant(Object from, Converter converter)
     * static Duration  toDuration(Object from, Converter converter)
     * static LocalTime toLocalTime(Object from, Converter converter)
     * static LocalDate toLocalDate(Object from, Converter converter)
     * static LocalDateTime toLocalDateTime(Object from, Converter converter)
     * static OffsetTime   toOffsetTime(Object from, Converter converter)
     * static OffsetDateTime toOffsetDateTime(Object from, Converter converter)
     * static ZonedDateTime  toZonedDateTime(Object from, Converter converter)
     * static Date          toDate(Object from, Converter converter)
     * static java.sql.Date toSqlDate(Object from, Converter converter)
     * static Timestamp     toTimestamp(Object from, Converter converter)
     * static BigInteger    toBigInteger(Object from, Converter converter)
     * static String        toString(Object from, Converter converter)
     * static UUID          toUUID(Object from, Converter converter)
     * static BigDecimal    secondsAndNanosToDouble(long seconds, long nanos)
     */

    /* -------------------------------------------------------------
     *  Basic functional tests
     * ------------------------------------------------------------- */

    @Test
    public void testToCalendar() {
        Converter conv = defaultConverter();
        // 1.234 seconds → 1234 milliseconds
        BigDecimal seconds = new BigDecimal("1.234");
        Calendar cal = BigDecimalConversions.toCalendar(seconds, conv);
        assertEquals(1234L, cal.getTimeInMillis());
    }

    @Test
    public void testToInstant() {
        Converter conv = defaultConverter();
        // 1609459200.123456789 = 2021‑01‑01T00:00:00.123456789Z
        BigDecimal bd = new BigDecimal("1609459200.123456789");
        Instant instant = BigDecimalConversions.toInstant(bd, conv);
        Instant expected = Instant.ofEpochSecond(1609459200L, 123456789L);
        assertEquals(expected, instant);
    }

    @Test
    public void testToDuration() {
        Converter conv = defaultConverter();
        // 90.5 seconds = 1 minute 30.5 seconds
        BigDecimal bd = new BigDecimal("90.5");
        Duration dur = BigDecimalConversions.toDuration(bd, conv);
        Duration expected = Duration.ofSeconds(90L, 500_000_000L);
        assertEquals(expected, dur);
    }

    @Test
    public void testToLocalTime() {
        Converter conv = defaultConverter();
        // 12:34:56.789123456 → total seconds = 45296.789123456
        BigDecimal seconds = new BigDecimal("45296.789123456");
        LocalTime lt = BigDecimalConversions.toLocalTime(seconds, conv);
        LocalTime expected = LocalTime.of(12, 34, 56, 789_123_456);
        assertEquals(expected, lt);
    }

    @Test
    public void testToLocalDate() {
        Converter conv = defaultConverter();
        // 2022‑03‑15T00:00:00Z  → epoch seconds for that date (UTC)
        BigDecimal bd = new BigDecimal("1647302400"); // 2022‑03‑15 00:00:00 UTC
        LocalDate ld = BigDecimalConversions.toLocalDate(bd, conv);
        LocalDate expected = LocalDate.of(2022, 3, 15);
        assertEquals(expected, ld);
    }

    @Test
    public void testToLocalDateTime() {
        Converter conv = defaultConverter();
        // 2022‑03‑15T12:30:45.123456789Z
        BigDecimal bd = new BigDecimal("1647348645.123456789");
        LocalDateTime ldt = BigDecimalConversions.toLocalDateTime(bd, conv);
        LocalDateTime expected = LocalDateTime.ofInstant(
                Instant.ofEpochSecond(1647348645L, 123_456_789L),
                conv.getOptions().getZoneId());
        assertEquals(expected, ldt);
    }

    @Test
    public void testToOffsetTime() {
        Converter conv = defaultConverter();
        // 13:45:30.250000000 → seconds = 49530.25
        BigDecimal seconds = new BigDecimal("49530.25");
        OffsetTime ot = BigDecimalConversions.toOffsetTime(seconds, conv);
        OffsetTime expected = OffsetTime.ofInstant(
                Instant.ofEpochSecond(49530L, 250_000_000L),
                conv.getOptions().getZoneId());
        assertEquals(expected, ot);
    }

    @Test
    public void testToOffsetDateTime() {
        Converter conv = defaultConverter();
        // 2020‑06‑01T08:15:00Z
        BigDecimal bd = new BigDecimal("1590996900");
        OffsetDateTime odt = BigDecimalConversions.toOffsetDateTime(bd, conv);
        OffsetDateTime expected = Instant.ofEpochSecond(1590996900L)
                .atZone(conv.getOptions().getZoneId())
                .toOffsetDateTime();
        assertEquals(expected, odt);
    }

    @Test
    public void testToZonedDateTime() {
        Converter conv = defaultConverter();
        // 2021‑12‑31T23:59:59.999999999Z
        BigDecimal bd = new BigDecimal("1640995199.999999999");
        ZonedDateTime zdt = BigDecimalConversions.toZonedDateTime(bd, conv);
        ZonedDateTime expected = Instant.ofEpochSecond(1640995199L, 999_999_999L)
                .atZone(conv.getOptions().getZoneId());
        assertEquals(expected, zdt);
    }

    @Test
    public void testToDate() {
        Converter conv = defaultConverter();
        BigDecimal bd = new BigDecimal("1622505600"); // 2021‑06‑01T00:00:00Z
        Date date = BigDecimalConversions.toDate(bd, conv);
        Date expected = Date.from(Instant.ofEpochSecond(1622505600L));
        assertEquals(expected, date);
    }

    @Test
    public void testToSqlDate() {
        Converter conv = defaultConverter();
        // 2021‑07‑04T00:00:00Z
        BigDecimal bd = new BigDecimal("1625356800");
        java.sql.Date sqlDate = BigDecimalConversions.toSqlDate(bd, conv);
        java.sql.Date expected = java.sql.Date.valueOf(LocalDate.of(2021, 7, 4));
        assertEquals(expected, sqlDate);
    }

    @Test
    public void testToTimestamp() {
        Converter conv = defaultConverter();
        // 2021‑08‑15T12:30:45.123Z
        BigDecimal bd = new BigDecimal("1629027045.123");
        Timestamp ts = BigDecimalConversions.toTimestamp(bd, conv);
        Timestamp expected = Timestamp.from(Instant.ofEpochSecond(1629027045L, 123_000_000L));
        assertEquals(expected, ts);
    }

    @Test
    public void testToBigInteger() {
        Converter conv = defaultConverter();
        BigDecimal bd = new BigDecimal("12345678901234567890");
        BigInteger bi = BigDecimalConversions.toBigInteger(bd, conv);
        assertEquals(new BigInteger("12345678901234567890"), bi);
    }

    @Test
    public void testToString() {
        Converter conv = defaultConverter();
        // value with trailing zeros
        BigDecimal bd = new BigDecimal("123.45000");
        String s = BigDecimalConversions.toString(bd, conv);
        assertEquals("123.45", s);

        // zero should be "0"
        assertEquals("0", BigDecimalConversions.toString(BigDecimal.ZERO, conv));
    }

    @Test
    public void testToUUID() {
        Converter conv = defaultConverter();
        // UUID(0,0) corresponds to a BigInteger value of 0
        UUID uuid = BigDecimalConversions.toUUID(BigDecimal.ZERO, conv);
        assertEquals(new UUID(0L, 0L), uuid);
    }

    @Test
    public void testSecondsAndNanosToDouble() {
        BigDecimal result = BigDecimalConversions.secondsAndNanosToDouble(10L, 250_000_000L);
        // 10 + 0.25 = 10.25
        assertEquals(new BigDecimal("10.25"), result);
    }

    /* -------------------------------------------------------------
     *  Edge‑case / exception tests
     * ------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void testToLocalTime_Negative() {
        Converter conv = defaultConverter();
        BigDecimal negative = new BigDecimal("-0.1");
        BigDecimalConversions.toLocalTime(negative, conv);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToLocalTime_TooLarge() {
        Converter conv = defaultConverter();
        // 24 hours = 86400 seconds – exceeds the allowed max 86399.999999999
        BigDecimal tooLarge = new BigDecimal("86400");
        BigDecimalConversions.toLocalTime(tooLarge, conv);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToOffsetTime_Negative() {
        Converter conv = defaultConverter();
        BigDecimal negative = new BigDecimal("-5");
        BigDecimalConversions.toOffsetTime(negative, conv);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToOffsetTime_TooLarge() {
        Converter conv = defaultConverter();
        // Same limit as LocalTime (the method builds an Instant, but we keep the same validation)
        BigDecimal tooLarge = new BigDecimal("86401");
        BigDecimalConversions.toOffsetTime(tooLarge, conv);
    }

    @Test
    public void testToLocalTime_BoundaryValues() {
        Converter conv = defaultConverter();
        // Exactly 0 seconds → 00:00:00
        LocalTime ltZero = BigDecimalConversions.toLocalTime(BigDecimal.ZERO, conv);
        assertEquals(LocalTime.MIDNIGHT, ltZero);

        // Maximum allowed value 86399.999999999 → 23:59:59.999999999
        BigDecimal max = new BigDecimal("86399.999999999");
        LocalTime ltMax = BigDecimalConversions.toLocalTime(max, conv);
        assertEquals(LocalTime.of(23, 59, 59, 999_999_999), ltMax);
    }

    @Test
    public void testToOffsetTime_BoundaryValues() {
        Converter conv = defaultConverter();
        // 0 seconds → offset time at epoch
        OffsetTime otZero = BigDecimalConversions.toOffsetTime(BigDecimal.ZERO, conv);
        OffsetTime expectedZero = OffsetTime.ofInstant(Instant.EPOCH, conv.getOptions().getZoneId());
        assertEquals(expectedZero, otZero);

        // Max value same as for LocalTime
        BigDecimal max = new BigDecimal("86399.999999999");
        OffsetTime otMax = BigDecimalConversions.toOffsetTime(max, conv);
        OffsetTime expectedMax = OffsetTime.ofInstant(
                Instant.ofEpochSecond(86399L, 999_999_999L),
                conv.getOptions().getZoneId());
        assertEquals(expectedMax, otMax);
    }

    @Test
    public void testToString_ZeroAndScale() {
        Converter conv = defaultConverter();
        // Different scales of zero should all become "0"
        assertEquals("0", BigDecimalConversions.toString(new BigDecimal("0.0000"), conv));
        assertEquals("0", BigDecimalConversions.toString(new BigDecimal("-0.0"), conv));
    }

    @Test
    public void testSecondsAndNanosToDouble_Zeroes() {
        assertEquals(BigDecimal.ZERO, BigDecimalConversions.secondsAndNanosToDouble(0L, 0L));
    }
}
