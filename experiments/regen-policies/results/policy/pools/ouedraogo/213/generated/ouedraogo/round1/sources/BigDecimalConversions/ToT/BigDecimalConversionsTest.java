package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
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
import java.util.TimeZone;
import java.util.UUID;

import static org.junit.Assert.*;

public class BigDecimalConversionsTest {

    private Converter utcConverter;

    @Before
    public void setUp() {
        // Build a Converter that works with UTC – this makes all temporal conversions deterministic.
        ConverterOptions options = new ConverterOptions();
        options.setTimeZone(TimeZone.getTimeZone("UTC"));
        options.setZoneId(ZoneId.of("UTC"));
        utcConverter = new Converter(options);
    }

    /* ---------------------------------------------------------------------- */
    /*  Calendar conversion                                                    */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testToCalendar_Typical() {
        // 2.345 seconds -> 2345 milliseconds
        BigDecimal seconds = new BigDecimal("2.345");
        Calendar cal = BigDecimalConversions.toCalendar(seconds, utcConverter);
        assertEquals(2345L, cal.getTimeInMillis());
    }

    @Test
    public void testToCalendar_Zero() {
        Calendar cal = BigDecimalConversions.toCalendar(BigDecimal.ZERO, utcConverter);
        assertEquals(0L, cal.getTimeInMillis());
    }

    /* ---------------------------------------------------------------------- */
    /*  Instant conversion                                                     */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testToInstant_Typical() {
        // 10.123456789 seconds => epoch second 10, nanos 123456789
        BigDecimal seconds = new BigDecimal("10.123456789");
        Instant instant = BigDecimalConversions.toInstant(seconds, utcConverter);
        assertEquals(10L, instant.getEpochSecond());
        assertEquals(123456789L, instant.getNano());
    }

    @Test
    public void testToInstant_WholeSecondsOnly() {
        BigDecimal seconds = new BigDecimal("42");
        Instant instant = BigDecimalConversions.toInstant(seconds, utcConverter);
        assertEquals(42L, instant.getEpochSecond());
        assertEquals(0L, instant.getNano());
    }

    /* ---------------------------------------------------------------------- */
    /*  Duration conversion                                                    */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testToDuration_Typical() {
        BigDecimal seconds = new BigDecimal("5.5"); // 5 seconds + 0.5s = 500_000_000 ns
        Duration dur = BigDecimalConversions.toDuration(seconds, utcConverter);
        assertEquals(5L, dur.getSeconds());
        assertEquals(500_000_000L, dur.getNano());
    }

    @Test
    public void testToDuration_Zero() {
        Duration dur = BigDecimalConversions.toDuration(BigDecimal.ZERO, utcConverter);
        assertEquals(Duration.ZERO, dur);
    }

    /* ---------------------------------------------------------------------- */
    /*  LocalTime conversion                                                   */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testToLocalTime_Typical() {
        // 3661.5 seconds => 01:01:01.500000000
        BigDecimal seconds = new BigDecimal("3661.5");
        LocalTime lt = BigDecimalConversions.toLocalTime(seconds, utcConverter);
        assertEquals(LocalTime.of(1, 1, 1, 500_000_000), lt);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToLocalTime_NegativeFails() {
        BigDecimal seconds = new BigDecimal("-1");
        BigDecimalConversions.toLocalTime(seconds, utcConverter);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToLocalTime_TooLargeFails() {
        // 86400 seconds is exactly 24h, which is out of the allowed range (max 86399.999999999)
        BigDecimal seconds = new BigDecimal("86400");
        BigDecimalConversions.toLocalTime(seconds, utcConverter);
    }

    /* ---------------------------------------------------------------------- */
    /*  LocalDate conversion                                                   */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testToLocalDate_Epoch() {
        // 0 seconds since epoch => 1970-01-01 in UTC
        LocalDate ld = BigDecimalConversions.toLocalDate(BigDecimal.ZERO, utcConverter);
        assertEquals(LocalDate.of(1970, 1, 1), ld);
    }

    @Test
    public void testToLocalDate_NonZero() {
        // 86400*2 seconds => 1970-01-03
        BigDecimal seconds = new BigDecimal(86400L * 2);
        LocalDate ld = BigDecimalConversions.toLocalDate(seconds, utcConverter);
        assertEquals(LocalDate.of(1970, 1, 3), ld);
    }

    /* ---------------------------------------------------------------------- */
    /*  LocalDateTime conversion                                               */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testToLocalDateTime_Typical() {
        // 1609459200 seconds = 2021-01-01T00:00:00Z
        BigDecimal seconds = new BigDecimal("1609459200");
        LocalDateTime ldt = BigDecimalConversions.toLocalDateTime(seconds, utcConverter);
        assertEquals(LocalDateTime.of(2021, 1, 1, 0, 0), ldt);
    }

    /* ---------------------------------------------------------------------- */
    /*  OffsetTime conversion                                                  */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testToOffsetTime_Typical() {
        // 3661.75 seconds = 01:01:01.750000000 UTC
        BigDecimal seconds = new BigDecimal("3661.75");
        OffsetTime ot = BigDecimalConversions.toOffsetTime(seconds, utcConverter);
        assertEquals(OffsetTime.of(LocalTime.of(1, 1, 1, 750_000_000), ZoneOffset.UTC), ot);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToOffsetTime_OutOfRangeFails() {
        // 90000 seconds > 24h
        BigDecimal seconds = new BigDecimal("90000");
        BigDecimalConversions.toOffsetTime(seconds, utcConverter);
    }

    /* ---------------------------------------------------------------------- */
    /*  OffsetDateTime conversion                                              */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testToOffsetDateTime_Typical() {
        // 1609459200 seconds = 2021-01-01T00:00:00Z
        BigDecimal seconds = new BigDecimal("1609459200");
        OffsetDateTime odt = BigDecimalConversions.toOffsetDateTime(seconds, utcConverter);
        assertEquals(OffsetDateTime.ofInstant(Instant.ofEpochSecond(1609459200L), ZoneOffset.UTC), odt);
    }

    /* ---------------------------------------------------------------------- */
    /*  ZonedDateTime conversion                                               */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testToZonedDateTime_Typical() {
        // 1609459200 seconds => 2021-01-01T00:00:00Z
        BigDecimal seconds = new BigDecimal("1609459200");
        ZonedDateTime zdt = BigDecimalConversions.toZonedDateTime(seconds, utcConverter);
        assertEquals(ZonedDateTime.ofInstant(Instant.ofEpochSecond(1609459200L), ZoneId.of("UTC")), zdt);
    }

    /* ---------------------------------------------------------------------- */
    /*  Date conversion                                                        */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testToDate_Typical() {
        // 123.456 seconds => 123456 ms after epoch
        BigDecimal seconds = new BigDecimal("123.456");
        Date date = BigDecimalConversions.toDate(seconds, utcConverter);
        assertEquals(123456L, date.getTime());
    }

    /* ---------------------------------------------------------------------- */
    /*  java.sql.Date conversion                                                */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testToSqlDate_Typical() {
        // 0 seconds => 1970-01-01
        java.sql.Date sqlDate = BigDecimalConversions.toSqlDate(BigDecimal.ZERO, utcConverter);
        assertEquals(java.sql.Date.valueOf(LocalDate.of(1970, 1, 1)), sqlDate);
    }

    @Test
    public void testToSqlDate_WithTimeComponentIgnored() {
        // 86400*2 + 12 hours => 1970-01-03 (date part only)
        BigDecimal seconds = new BigDecimal(86400L * 2 + 12 * 3600);
        java.sql.Date sqlDate = BigDecimalConversions.toSqlDate(seconds, utcConverter);
        assertEquals(java.sql.Date.valueOf(LocalDate.of(1970, 1, 3)), sqlDate);
    }

    /* ---------------------------------------------------------------------- */
    /*  Timestamp conversion                                                   */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testToTimestamp_Typical() {
        BigDecimal seconds = new BigDecimal("10.5"); // 10.5 sec = 10500 ms
        Timestamp ts = BigDecimalConversions.toTimestamp(seconds, utcConverter);
        assertEquals(10L, ts.getTime() / 1000); // seconds part
        assertEquals(500_000_000, ts.getNanos()); // nanos part
    }

    /* ---------------------------------------------------------------------- */
    /*  BigInteger conversion                                                  */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testToBigInteger_Typical() {
        BigDecimal bd = new BigDecimal("12345678901234567890");
        BigInteger bi = BigDecimalConversions.toBigInteger(bd, utcConverter);
        assertEquals(new BigInteger("12345678901234567890"), bi);
    }

    /* ---------------------------------------------------------------------- */
    /*  String conversion                                                       */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testToString_TrailingZerosStripped() {
        BigDecimal bd = new BigDecimal("123.45000");
        String s = BigDecimalConversions.toString(bd, utcConverter);
        assertEquals("123.45", s);
    }

    @Test
    public void testToString_NoFraction() {
        BigDecimal bd = new BigDecimal("1000");
        String s = BigDecimalConversions.toString(bd, utcConverter);
        assertEquals("1000", s);
    }

    /* ---------------------------------------------------------------------- */
    /*  UUID conversion                                                         */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testToUUID_Typical() {
        UUID original = UUID.randomUUID();

        // Convert UUID -> BigInteger (hex string without dashes) -> BigDecimal
        String hex = original.toString().replace("-", "");
        BigInteger bi = new BigInteger(hex, 16);
        BigDecimal bd = new BigDecimal(bi);

        UUID result = BigDecimalConversions.toUUID(bd, utcConverter);
        assertEquals(original, result);
    }

    /* ---------------------------------------------------------------------- */
    /*  secondsAndNanosToDouble conversion                                      */
    /* ---------------------------------------------------------------------- */
    @Test
    public void testSecondsAndNanosToDouble_Typical() {
        BigDecimal result = BigDecimalConversions.secondsAndNanosToDouble(12L, 345_000_000L);
        assertEquals(new BigDecimal("12.345"), result);
    }

    @Test
    public void testSecondsAndNanosToDouble_NanosZero() {
        BigDecimal result = BigDecimalConversions.secondsAndNanosToDouble(7L, 0L);
        assertEquals(new BigDecimal("7"), result);
    }
}
