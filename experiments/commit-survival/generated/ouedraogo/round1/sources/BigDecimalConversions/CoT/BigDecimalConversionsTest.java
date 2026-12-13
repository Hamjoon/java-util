package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;
import java.util.UUID;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class BigDecimalConversionsTest {

    /** --------------------------------------------------------------------
     *  Helper to create a mock Converter whose ConverterOptions return the
     *  system default TimeZone and ZoneId.  The mock is sufficient for the
     *  static conversion methods in BigDecimalConversions which only query
     *  these two values.
     *  -------------------------------------------------------------------- */
    private static Converter mockConverter() {
        Converter converter = Mockito.mock(Converter.class);
        ConverterOptions options = Mockito.mock(ConverterOptions.class);
        Mockito.when(converter.getOptions()).thenReturn(options);
        Mockito.when(options.getTimeZone()).thenReturn(TimeZone.getDefault());
        Mockito.when(options.getZoneId()).thenReturn(ZoneId.systemDefault());
        return converter;
    }

    /** --------------------------------------------------------------------
     *  List of public (package‑private static) methods in BigDecimalConversions
     *
     *  static Calendar               toCalendar(Object, Converter)
     *  static Instant                toInstant(Object, Converter)
     *  static Duration               toDuration(Object, Converter)
     *  static LocalTime              toLocalTime(Object, Converter)
     *  static LocalDate              toLocalDate(Object, Converter)
     *  static LocalDateTime          toLocalDateTime(Object, Converter)
     *  static OffsetDateTime         toOffsetDateTime(Object, Converter)
     *  static ZonedDateTime          toZonedDateTime(Object, Converter)
     *  static Date                   toDate(Object, Converter)
     *  static java.sql.Date          toSqlDate(Object, Converter)
     *  static Timestamp              toTimestamp(Object, Converter)
     *  static BigInteger             toBigInteger(Object, Converter)
     *  static String                 toString(Object, Converter)
     *  static UUID                   toUUID(Object, Converter)
     *  static BigDecimal             secondsAndNanosToDouble(long, long)
     *  -------------------------------------------------------------------- */

    // --------------------------------------------------------------------
    // Basic functional tests
    // --------------------------------------------------------------------
    @Test
    public void testToCalendar_basic() {
        Converter conv = mockConverter();
        BigDecimal seconds = new BigDecimal("12345.678"); // 12345.678 seconds
        Calendar cal = BigDecimalConversions.toCalendar(seconds, conv);
        long expectedMillis = seconds.multiply(BigDecimal.valueOf(1000)).longValue();
        assertEquals(expectedMillis, cal.getTimeInMillis());
        assertEquals(TimeZone.getDefault(), cal.getTimeZone());
    }

    @Test
    public void testToInstant_basic() {
        Converter conv = mockConverter();
        // 10 seconds and 500,000,000 nanoseconds (0.5 sec)
        BigDecimal seconds = new BigDecimal("10.5");
        Instant instant = BigDecimalConversions.toInstant(seconds, conv);
        assertEquals(10L, instant.getEpochSecond());
        assertEquals(500_000_000L, instant.getNano());
    }

    @Test
    public void testToDuration_basic() {
        Converter conv = mockConverter();
        BigDecimal seconds = new BigDecimal("2.250000001"); // 2 seconds + 250,000,001 ns
        Duration dur = BigDecimalConversions.toDuration(seconds, conv);
        assertEquals(2L, dur.getSeconds());
        assertEquals(250_000_001L, dur.getNano());
    }

    @Test
    public void testToLocalTime_basic() {
        Converter conv = mockConverter();
        // 01:02:03.123456789 -> total seconds = 1*3600 + 2*60 + 3 + 0.123456789 = 3723.123456789
        BigDecimal seconds = new BigDecimal("3723.123456789");
        LocalTime lt = BigDecimalConversions.toLocalTime(seconds, conv);
        assertEquals(LocalTime.of(1, 2, 3, 123_456_789), lt);
    }

    @Test
    public void testToLocalDate_basic() {
        Converter conv = mockConverter();
        // Use epoch seconds that correspond to 2020‑01‑01
        BigDecimal seconds = BigDecimal.valueOf(1577836800L); // 2020‑01‑01T00:00:00Z
        LocalDate ld = BigDecimalConversions.toLocalDate(seconds, conv);
        assertEquals(LocalDate.of(2020, 1, 1), ld);
    }

    @Test
    public void testToLocalDateTime_basic() {
        Converter conv = mockConverter();
        // 2021‑06‑15T12:34:56.789
        BigDecimal seconds = new BigDecimal("1623766496.789");
        LocalDateTime ldt = BigDecimalConversions.toLocalDateTime(seconds, conv);
        assertEquals(LocalDateTime.of(2021, 6, 15, 12, 34, 56, 789_000_000), ldt);
    }

    @Test
    public void testToOffsetDateTime_basic() {
        Converter conv = mockConverter();
        // 2022‑12‑31T23:59:59.999999999Z
        BigDecimal seconds = new BigDecimal("1672531199.999999999");
        OffsetDateTime odt = BigDecimalConversions.toOffsetDateTime(seconds, conv);
        assertEquals(OffsetDateTime.ofInstant(Instant.ofEpochSecond(1672531199, 999_999_999), ZoneId.systemDefault()), odt);
    }

    @Test
    public void testToZonedDateTime_basic() {
        Converter conv = mockConverter();
        BigDecimal seconds = new BigDecimal("0"); // epoch
        ZonedDateTime zdt = BigDecimalConversions.toZonedDateTime(seconds, conv);
        assertEquals(Instant.EPOCH.atZone(ZoneId.systemDefault()), zdt);
    }

    @Test
    public void testToDate_basic() {
        Converter conv = mockConverter();
        BigDecimal seconds = new BigDecimal("1"); // 1 second after epoch
        Date date = BigDecimalConversions.toDate(seconds, conv);
        assertEquals(Date.from(Instant.ofEpochSecond(1)), date);
    }

    @Test
    public void testToSqlDate_basic() {
        Converter conv = mockConverter();
        BigDecimal seconds = new BigDecimal("86400"); // exactly one day after epoch
        java.sql.Date sqlDate = BigDecimalConversions.toSqlDate(seconds, conv);
        assertEquals(java.sql.Date.valueOf(LocalDate.ofEpochDay(1)), sqlDate);
    }

    @Test
    public void testToTimestamp_basic() {
        Converter conv = mockConverter();
        BigDecimal seconds = new BigDecimal("123.456");
        Timestamp ts = BigDecimalConversions.toTimestamp(seconds, conv);
        Instant expected = Instant.ofEpochSecond(123, 456_000_000);
        assertEquals(Timestamp.from(expected), ts);
    }

    @Test
    public void testToBigInteger_basic() {
        Converter conv = mockConverter();
        BigDecimal bd = new BigDecimal("12345678901234567890");
        BigInteger bi = BigDecimalConversions.toBigInteger(bd, conv);
        assertEquals(new BigInteger("12345678901234567890"), bi);
    }

    @Test
    public void testToString_stripsTrailingZeros() {
        Converter conv = mockConverter();
        BigDecimal bd = new BigDecimal("123.45000");
        String s = BigDecimalConversions.toString(bd, conv);
        assertEquals("123.45", s);
    }

    @Test
    public void testToUUID_zero() {
        Converter conv = mockConverter();
        BigDecimal bd = BigDecimal.ZERO; // maps to BigInteger 0
        UUID uuid = BigDecimalConversions.toUUID(bd, conv);
        // The expected UUID for a zero‑valued BigInteger is UUID(0,0)
        assertEquals(new UUID(0L, 0L), uuid);
    }

    @Test
    public void testSecondsAndNanosToDouble_basic() {
        BigDecimal result = BigDecimalConversions.secondsAndNanosToDouble(5L, 250_000_000L);
        assertEquals(new BigDecimal("5.250000000"), result);
    }

    @Test
    public void testSecondsAndNanosToDouble_nanoEdge() {
        // 999,999,999 nanos should be represented as .999999999
        BigDecimal result = BigDecimalConversions.secondsAndNanosToDouble(0L, 999_999_999L);
        assertEquals(new BigDecimal("0.999999999"), result);
    }

    // --------------------------------------------------------------------
    // Edge‑case / exception tests
    // --------------------------------------------------------------------
    @Test(expected = IllegalArgumentException.class)
    public void testToLocalTime_negativeSeconds() {
        Converter conv = mockConverter();
        BigDecimal negative = new BigDecimal("-0.1");
        BigDecimalConversions.toLocalTime(negative, conv);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToLocalTime_exceedsOneDay() {
        Converter conv = mockConverter();
        // 24 hours = 86400 seconds, which is out of range (max 86399.999999999)
        BigDecimal tooLarge = new BigDecimal("86400");
        BigDecimalConversions.toLocalTime(tooLarge, conv);
    }

    @Test
    public void testToCalendar_fractionalSecondsRounding() {
        Converter conv = mockConverter();
        // 0.999 seconds -> 999 milliseconds (floor when longValue())
        BigDecimal seconds = new BigDecimal("0.999");
        Calendar cal = BigDecimalConversions.toCalendar(seconds, conv);
        assertEquals(999L, cal.getTimeInMillis());
    }

    @Test
    public void testToInstant_largeFractionalPart() {
        Converter conv = mockConverter();
        // 1.000000001 seconds -> 1 second + 1 nanosecond
        BigDecimal seconds = new BigDecimal("1.000000001");
        Instant instant = BigDecimalConversions.toInstant(seconds, conv);
        assertEquals(1L, instant.getEpochSecond());
        assertEquals(1L, instant.getNano());
    }

    @Test
    public void testToString_zeroValue() {
        Converter conv = mockConverter();
        BigDecimal zero = BigDecimal.ZERO;
        String s = BigDecimalConversions.toString(zero, conv);
        assertEquals("0", s);
    }
}
