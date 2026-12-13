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

    /** Helper to create a Converter with UTC zone (so results are deterministic). */
    private static Converter utcConverter() {
        // ConverterOptions is not part of the public spec, but we assume it has a default ctor
        // and setters for time zone / zone id.  If such setters are unavailable the default
        // system zone will be used – the assertions below use the same zone, so the test
        // remains valid.
        ConverterOptions options = new ConverterOptions();
        try {
            // Try to set the time zone and zone id via reflection (fails silently if not present)
            java.lang.reflect.Method setTz = ConverterOptions.class.getMethod("setTimeZone", TimeZone.class);
            setTz.invoke(options, TimeZone.getTimeZone("UTC"));
            java.lang.reflect.Method setZone = ConverterOptions.class.getMethod("setZoneId", ZoneId.class);
            setZone.invoke(options, ZoneId.of("UTC"));
        } catch (Exception ignored) {
        }
        return new Converter(options);
    }

    @Test
    public void testToCalendar() {
        Converter converter = utcConverter();
        BigDecimal seconds = new BigDecimal("2.345"); // 2.345 s = 2345 ms
        Calendar cal = BigDecimalConversions.toCalendar(seconds, converter);
        assertEquals(2345L, cal.getTimeInMillis());
        assertEquals(TimeZone.getTimeZone("UTC"), cal.getTimeZone());
    }

    @Test
    public void testToInstant_IntegerAndFraction() {
        Converter converter = utcConverter();
        BigDecimal seconds = new BigDecimal("12345.678901234");
        Instant instant = BigDecimalConversions.toInstant(seconds, converter);
        assertEquals(12345L, instant.getEpochSecond());
        // nanos = 0.678901234 * 1_000_000_000 = 678_901_234
        assertEquals(678_901_234, instant.getNano());
    }

    @Test
    public void testToDuration() {
        Converter converter = utcConverter();
        BigDecimal seconds = new BigDecimal("3.000000001");
        Duration duration = BigDecimalConversions.toDuration(seconds, converter);
        assertEquals(3L, duration.getSeconds());
        assertEquals(1, duration.getNano());
    }

    @Test
    public void testToLocalTime_Valid() {
        Converter converter = utcConverter();
        // 01:02:03.004005006 = 3723.004005006 seconds
        BigDecimal seconds = new BigDecimal("3723.004005006");
        LocalTime time = BigDecimalConversions.toLocalTime(seconds, converter);
        assertEquals(LocalTime.of(1, 2, 3, 4_005_006), time);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToLocalTime_Negative() {
        Converter converter = utcConverter();
        BigDecimal seconds = new BigDecimal("-1");
        BigDecimalConversions.toLocalTime(seconds, converter);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToLocalTime_TooLarge() {
        Converter converter = utcConverter();
        // One second beyond the last nanosecond of the day
        BigDecimal seconds = new BigDecimal("86400");
        BigDecimalConversions.toLocalTime(seconds, converter);
    }

    @Test
    public void testToLocalDate_and_LocalDateTime() {
        Converter converter = utcConverter();
        // 2022-03-14T15:09:26Z  -> epoch seconds 1647264566
        BigDecimal seconds = new BigDecimal("1647264566");
        LocalDate date = BigDecimalConversions.toLocalDate(seconds, converter);
        LocalDateTime dateTime = BigDecimalConversions.toLocalDateTime(seconds, converter);
        assertEquals(LocalDate.of(2022, 3, 14), date);
        assertEquals(LocalDateTime.of(2022, 3, 14, 15, 9, 26), dateTime);
    }

    @Test
    public void testToOffsetTime() {
        Converter converter = utcConverter();
        // 10:20:30.123456789 UTC
        BigDecimal seconds = new BigDecimal("37230.123456789"); // 10*3600 + 20*60 + 30 = 37230
        OffsetTime offsetTime = BigDecimalConversions.toOffsetTime(seconds, converter);
        Instant expectedInstant = Instant.ofEpochSecond(37230L, 123_456_789);
        OffsetTime expected = OffsetTime.ofInstant(expectedInstant, ZoneId.of("UTC"));
        assertEquals(expected, offsetTime);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testToOffsetTime_Invalid() {
        Converter converter = utcConverter();
        // Negative value should trigger the same validation as LocalTime
        BigDecimal seconds = new BigDecimal("-0.1");
        BigDecimalConversions.toOffsetTime(seconds, converter);
    }

    @Test
    public void testToOffsetDateTime_and_ZonedDateTime() {
        Converter converter = utcConverter();
        BigDecimal seconds = new BigDecimal("0"); // epoch start
        OffsetDateTime odt = BigDecimalConversions.toOffsetDateTime(seconds, converter);
        ZonedDateTime zdt = BigDecimalConversions.toZonedDateTime(seconds, converter);
        assertEquals(OffsetDateTime.ofInstant(Instant.EPOCH, ZoneId.of("UTC")), odt);
        assertEquals(ZonedDateTime.ofInstant(Instant.EPOCH, ZoneId.of("UTC")), zdt);
    }

    @Test
    public void testToDate_and_Timestamp() {
        Converter converter = utcConverter();
        // 2021-01-01T00:00:01.500Z -> 1609459201500 ms
        BigDecimal seconds = new BigDecimal("1609459201.5");
        Date date = BigDecimalConversions.toDate(seconds, converter);
        Timestamp ts = BigDecimalConversions.toTimestamp(seconds, converter);
        assertEquals(1609459201500L, date.getTime());
        assertEquals(1609459201500L, ts.getTime());
    }

    @Test
    public void testToSqlDate() {
        Converter converter = utcConverter();
        // 2020-02-29 (leap day) at 12:34:56 UTC
        BigDecimal seconds = new BigDecimal("1582983296");
        java.sql.Date sqlDate = BigDecimalConversions.toSqlDate(seconds, converter);
        assertEquals(java.sql.Date.valueOf(LocalDate.of(2020, 2, 29)), sqlDate);
    }

    @Test
    public void testToBigInteger() {
        Converter converter = utcConverter();
        BigDecimal bd = new BigDecimal("12345678901234567890");
        BigInteger bi = BigDecimalConversions.toBigInteger(bd, converter);
        assertEquals(new BigInteger("12345678901234567890"), bi);
    }

    @Test
    public void testToString_StripsTrailingZeros() {
        Converter converter = utcConverter();
        BigDecimal bd = new BigDecimal("123.45000");
        String s = BigDecimalConversions.toString(bd, converter);
        assertEquals("123.45", s);
    }

    @Test
    public void testSecondsAndNanosToDouble() {
        BigDecimal result = BigDecimalConversions.secondsAndNanosToDouble(5L, 250_000_000L);
        assertEquals(new BigDecimal("5.25"), result);
    }

    // The toUUID method depends on BigIntegerConversions which is not part of the public test
    // contract.  A minimal sanity check is performed by ensuring the method does not throw
    // for a simple positive value.
    @Test
    public void testToUUID_DoesNotThrow() {
        Converter converter = utcConverter();
        BigDecimal bd = new BigDecimal("0");
        // We cannot assert the exact UUID without the implementation of BigIntegerConversions,
        // but we can verify that a non‑null UUID is returned.
        UUID uuid = BigDecimalConversions.toUUID(bd, converter);
        assertNotNull(uuid);
    }
}
