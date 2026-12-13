package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.util.Calendar;
import java.util.Date;
import java.util.UUID;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class BigDecimalConversionsTest {

    /* ----------------------------------------------------------------------
     * Helper – a minimal Converter with default options.  The real library
     * supplies a no‑arg Constructor for ConverterOptions, so we use it.
     * ---------------------------------------------------------------------- */
    private static Converter defaultConverter() {
        return new Converter(new ConverterOptions());
    }

    /* ----------------------------------------------------------------------
     * 1. toCalendar
     * ---------------------------------------------------------------------- */
    @Test
    public void testToCalendar_TypicalValue() {
        Converter conv = defaultConverter();
        BigDecimal seconds = new BigDecimal("12345.678"); // 12345.678 seconds
        Calendar cal = BigDecimalConversions.toCalendar(seconds, conv);
        // 1 second = 1000 ms, so expected millis = 12345678
        assertEquals(12345678L, cal.getTimeInMillis());
    }

    @Test
    public void testToCalendar_NegativeValue() {
        Converter conv = defaultConverter();
        BigDecimal seconds = new BigDecimal("-10.5"); // -10.5 seconds
        Calendar cal = BigDecimalConversions.toCalendar(seconds, conv);
        assertEquals(-10500L, cal.getTimeInMillis());
    }

    /* ----------------------------------------------------------------------
     * 2. toInstant
     * ---------------------------------------------------------------------- */
    @Test
    public void testToInstant_WholeAndFractionalSeconds() {
        Converter conv = defaultConverter();
        BigDecimal seconds = new BigDecimal("1618033988.123456789"); // epoch seconds with nanos
        Instant instant = BigDecimalConversions.toInstant(seconds, conv);
        assertEquals(1618033988L, instant.getEpochSecond());
        assertEquals(123_456_789L, instant.getNano());
    }

    @Test
    public void testToInstant_NegativeSeconds() {
        Converter conv = defaultConverter();
        BigDecimal seconds = new BigDecimal("-1.5"); // -1.5 seconds = -1 sec, -500_000_000 nanos
        Instant instant = BigDecimalConversions.toInstant(seconds, conv);
        assertEquals(-1L, instant.getEpochSecond());
        assertEquals(500_000_000L, instant.getNano()); // Instant normalises negative nanos
    }

    /* ----------------------------------------------------------------------
     * 3. toDuration
     * ---------------------------------------------------------------------- */
    @Test
    public void testToDuration_Typical() {
        Converter conv = defaultConverter();
        BigDecimal seconds = new BigDecimal("42.001002003"); // 42 sec + 1_002_003 nanos
        Duration dur = BigDecimalConversions.toDuration(seconds, conv);
        assertEquals(42L, dur.getSeconds());
        assertEquals(1_002_003L, dur.getNano());
    }

    /* ----------------------------------------------------------------------
     * 4. toLocalTime
     * ---------------------------------------------------------------------- */
    @Test
    public void testToLocalTime_Typical() {
        Converter conv = defaultConverter();
        // 12:34:56.789123456 => seconds = 45296.789123456
        BigDecimal seconds = new BigDecimal("45296.789123456");
        LocalTime lt = BigDecimalConversions.toLocalTime(seconds, conv);
        assertEquals(LocalTime.of(12, 34, 56, 789_123_456), lt);
    }

    @Test
    public void testToLocalTime_Edge_Min() {
        Converter conv = defaultConverter();
        BigDecimal zero = BigDecimal.ZERO;
        LocalTime lt = BigDecimalConversions.toLocalTime(zero, conv);
        assertEquals(LocalTime.MIDNIGHT, lt);
    }

    @Test
    public void testToLocalTime_Edge_Max() {
        Converter conv = defaultConverter();
        // 23:59:59.999999999 = 86_399.999999999 seconds
        BigDecimal max = new BigDecimal("86399.999999999");
        LocalTime lt = BigDecimalConversions.toLocalTime(max, conv);
        assertEquals(LocalTime.of(23, 59, 59, 999_999_999), lt);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToLocalTime_NegativeThrows() {
        Converter conv = defaultConverter();
        BigDecimal negative = new BigDecimal("-0.1");
        BigDecimalConversions.toLocalTime(negative, conv);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToLocalTime_AboveRangeThrows() {
        Converter conv = defaultConverter();
        // One second beyond the max allowed
        BigDecimal tooBig = new BigDecimal("86400");
        BigDecimalConversions.toLocalTime(tooBig, conv);
    }

    /* ----------------------------------------------------------------------
     * 5. toLocalDate  (delegates to toZonedDateTime)
     * ---------------------------------------------------------------------- */
    @Test
    public void testToLocalDate_Typical() {
        Converter conv = defaultConverter();
        // 2021‑01‑01T00:00:00Z  => epoch seconds 1609459200
        BigDecimal seconds = new BigDecimal("1609459200");
        LocalDate ld = BigDecimalConversions.toLocalDate(seconds, conv);
        assertEquals(LocalDate.of(2021, 1, 1), ld);
    }

    /* ----------------------------------------------------------------------
     * 6. toLocalDateTime
     * ---------------------------------------------------------------------- */
    @Test
    public void testToLocalDateTime_Typical() {
        Converter conv = defaultConverter();
        // 2022‑02‑02T12:34:56.789Z => epoch seconds 1643819696.789
        BigDecimal seconds = new BigDecimal("1643819696.789");
        LocalDateTime ldt = BigDecimalConversions.toLocalDateTime(seconds, conv);
        assertEquals(LocalDateTime.of(2022, 2, 2, 12, 34, 56, 789_000_000), ldt);
    }

    /* ----------------------------------------------------------------------
     * 7. toOffsetDateTime
     * ---------------------------------------------------------------------- */
    @Test
    public void testToOffsetDateTime_Typical() {
        Converter conv = defaultConverter();
        BigDecimal seconds = new BigDecimal("0"); // epoch
        OffsetDateTime odt = BigDecimalConversions.toOffsetDateTime(seconds, conv);
        // Should be epoch at the converter's default ZoneOffset (usually UTC)
        assertEquals(OffsetDateTime.ofInstant(Instant.EPOCH, conv.getOptions().getZoneId()),
                     odt);
    }

    /* ----------------------------------------------------------------------
     * 8. toZonedDateTime
     * ---------------------------------------------------------------------- */
    @Test
    public void testToZonedDateTime_Typical() {
        Converter conv = defaultConverter();
        BigDecimal seconds = new BigDecimal("0");
        ZonedDateTime zdt = BigDecimalConversions.toZonedDateTime(seconds, conv);
        assertEquals(ZonedDateTime.ofInstant(Instant.EPOCH, conv.getOptions().getZoneId()), zdt);
    }

    /* ----------------------------------------------------------------------
     * 9. toDate
     * ---------------------------------------------------------------------- */
    @Test
    public void testToDate_Typical() {
        Converter conv = defaultConverter();
        BigDecimal seconds = new BigDecimal("1.5"); // 1.5 seconds after epoch
        Date date = BigDecimalConversions.toDate(seconds, conv);
        assertEquals(Date.from(Instant.ofEpochSecond(1, 500_000_000)), date);
    }

    /* ----------------------------------------------------------------------
     * 10. toSqlDate
     * ---------------------------------------------------------------------- */
    @Test
    public void testToSqlDate_Typical() {
        Converter conv = defaultConverter();
        BigDecimal seconds = new BigDecimal("86400"); // exactly one day after epoch
        java.sql.Date sqlDate = BigDecimalConversions.toSqlDate(seconds, conv);
        assertEquals(java.sql.Date.valueOf(LocalDate.ofEpochDay(1)), sqlDate);
    }

    /* ----------------------------------------------------------------------
     * 11. toTimestamp
     * ---------------------------------------------------------------------- */
    @Test
    public void testToTimestamp_Typical() {
        Converter conv = defaultConverter();
        BigDecimal seconds = new BigDecimal("1234567890.123456789");
        Timestamp ts = BigDecimalConversions.toTimestamp(seconds, conv);
        Instant expected = Instant.ofEpochSecond(1_234_567_890L, 123_456_789L);
        assertEquals(Timestamp.from(expected), ts);
    }

    /* ----------------------------------------------------------------------
     * 12. toBigInteger
     * ---------------------------------------------------------------------- */
    @Test
    public void testToBigInteger_Typical() {
        Converter conv = defaultConverter();
        BigDecimal bd = new BigDecimal("12345678901234567890");
        BigInteger bi = BigDecimalConversions.toBigInteger(bd, conv);
        assertEquals(new BigInteger("12345678901234567890"), bi);
    }

    /* ----------------------------------------------------------------------
     * 13. toString
     * ---------------------------------------------------------------------- */
    @Test
    public void testToString_Typical() {
        Converter conv = defaultConverter();
        BigDecimal bd = new BigDecimal("123.45000");
        String s = BigDecimalConversions.toString(bd, conv);
        assertEquals("123.45", s);
    }

    /* ----------------------------------------------------------------------
     * 14. toUUID
     * ---------------------------------------------------------------------- */
    @Test
    public void testToUUID_ZeroValue() {
        Converter conv = defaultConverter();
        BigDecimal zero = BigDecimal.ZERO;
        UUID uuid = BigDecimalConversions.toUUID(zero, conv);
        assertEquals(new UUID(0L, 0L), uuid);
    }

    @Test
    public void testToUUID_RandomValue() {
        Converter conv = defaultConverter();
        // Use a known 128‑bit value
        BigInteger bi = new BigInteger("123456789012345678901234567890123456", 10);
        BigDecimal bd = new BigDecimal(bi);
        UUID expected = BigIntegerConversions.toUUID(bi, conv);
        UUID actual = BigDecimalConversions.toUUID(bd, conv);
        assertEquals(expected, actual);
    }

    /* ----------------------------------------------------------------------
     * 15. secondsAndNanosToDouble
     * ---------------------------------------------------------------------- */
    @Test
    public void testSecondsAndNanosToDouble_Typical() {
        BigDecimal result = BigDecimalConversions.secondsAndNanosToDouble(10L, 500_000_000L);
        // 10.5 seconds
        assertEquals(new BigDecimal("10.5"), result);
    }

    @Test
    public void testSecondsAndNanosToDouble_NanoOverflow() {
        // nanos = 1_500_000_000 (1.5 seconds) should be 11.5 after scaling
        BigDecimal result = BigDecimalConversions.secondsAndNanosToDouble(10L, 1_500_000_000L);
        assertEquals(new BigDecimal("11.5"), result);
    }

    @Test
    public void testSecondsAndNanosToDouble_NegativeValues() {
        BigDecimal result = BigDecimalConversions.secondsAndNanosToDouble(-5L, -250_000_000L);
        // -5.25 seconds
        assertEquals(new BigDecimal("-5.25"), result);
    }
}
