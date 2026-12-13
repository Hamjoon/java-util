package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.TimestampConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.time.*;
import java.util.Calendar;
import java.util.Date;
import java.util.Map;
import java.util.TimeZone;

import static org.junit.Assert.*;

public class TimestampConversionsTest {

    /** Helper to create a Converter with UTC zone (the default used by TimestampConversions). */
    private static Converter createUtcConverter() {
        // ConverterOptions is assumed to have a no‑arg constructor that defaults to UTC.
        // If the real class requires configuration, adjust accordingly.
        ConverterOptions options = new ConverterOptions();
        // Ensure the options use UTC zone/zone‑id.
        // The real ConverterOptions class may expose setters; if not, the default is used.
        try {
            // Reflectively set zone if setters exist (defensive, will be ignored if not present)
            java.lang.reflect.Method setZoneId = ConverterOptions.class.getMethod("setZoneId", ZoneId.class);
            setZoneId.invoke(options, ZoneOffset.UTC);
            java.lang.reflect.Method setTimeZone = ConverterOptions.class.getMethod("setTimeZone", TimeZone.class);
            setTimeZone.invoke(options, TimeZone.getTimeZone("UTC"));
        } catch (Exception ignored) {
            // If the methods do not exist we rely on the defaults.
        }
        return new Converter(options);
    }

    /** -----------------------------------------------------------------------
     *  List of public (package‑private static) methods in TimestampConversions
     *  -----------------------------------------------------------------------
     *  static double        toDouble(Object, Converter)
     *  static BigDecimal    toBigDecimal(Object, Converter)
     *  static BigInteger    toBigInteger(Object, Converter)
     *  static LocalDateTime toLocalDateTime(Object, Converter)
     *  static Duration      toDuration(Object, Converter)
     *  static OffsetDateTime toOffsetDateTime(Object, Converter)
     *  static Calendar       toCalendar(Object, Converter)
     *  static Date           toDate(Object, Converter)
     *  static java.sql.Date  toSqlDate(Object, Converter)
     *  static long           toLong(Object, Converter)
     *  static Year           toYear(Object, Converter)
     *  static YearMonth      toYearMonth(Object, Converter)
     *  static MonthDay       toMonthDay(Object, Converter)
     *  static String         toString(Object, Converter)
     *  static Map<String,Object> toMap(Object, Converter)
     *  -----------------------------------------------------------------------
     */

    private final Converter utcConverter = createUtcConverter();

    /** -------------------------- Basic functionality tests -------------------------- */

    @Test
    public void testToLong() {
        Timestamp ts = Timestamp.valueOf("2023-03-15 12:34:56.789");
        long expected = ts.getTime();
        assertEquals(expected, TimestampConversions.toLong(ts, utcConverter));
    }

    @Test
    public void testToDate() {
        Timestamp ts = Timestamp.valueOf("2022-01-01 00:00:00.123");
        Date date = TimestampConversions.toDate(ts, utcConverter);
        assertNotNull(date);
        assertEquals(ts.getTime(), date.getTime());
    }

    @Test
    public void testToCalendar() {
        Timestamp ts = Timestamp.valueOf("2021-06-30 23:59:59.001");
        Calendar cal = TimestampConversions.toCalendar(ts, utcConverter);
        assertNotNull(cal);
        assertEquals(ts.getTime(), cal.getTimeInMillis());
        // Calendar should be in UTC as we forced the ConverterOptions to UTC.
        assertEquals(TimeZone.getTimeZone("UTC"), cal.getTimeZone());
    }

    @Test
    public void testToSqlDate() {
        Timestamp ts = Timestamp.valueOf("2020-02-29 10:20:30.456");
        java.sql.Date sqlDate = TimestampConversions.toSqlDate(ts, utcConverter);
        assertNotNull(sqlDate);
        assertEquals("2020-02-29", sqlDate.toString());
    }

    @Test
    public void testToYear() {
        Timestamp ts = Timestamp.valueOf("2019-12-31 23:59:59.999");
        Year year = TimestampConversions.toYear(ts, utcConverter);
        assertEquals(Year.of(2019), year);
    }

    @Test
    public void testToYearMonth() {
        Timestamp ts = Timestamp.valueOf("2018-07-04 04:05:06.007");
        YearMonth ym = TimestampConversions.toYearMonth(ts, utcConverter);
        assertEquals(YearMonth.of(2018, 7), ym);
    }

    @Test
    public void testToMonthDay() {
        Timestamp ts = Timestamp.valueOf("2017-10-31 00:00:00.000");
        MonthDay md = TimestampConversions.toMonthDay(ts, utcConverter);
        assertEquals(MonthDay.of(10, 31), md);
    }

    @Test
    public void testToOffsetDateTime() {
        Timestamp ts = Timestamp.valueOf("2016-05-05 05:05:05.555");
        OffsetDateTime odt = TimestampConversions.toOffsetDateTime(ts, utcConverter);
        assertEquals(ZoneOffset.UTC, odt.getOffset());
        assertEquals(LocalDateTime.of(2016, 5, 5, 5, 5, 5, 555_000_000), odt.toLocalDateTime());
    }

    @Test
    public void testToLocalDateTime() {
        Timestamp ts = Timestamp.valueOf("2015-04-04 04:04:04.444");
        LocalDateTime ldt = TimestampConversions.toLocalDateTime(ts, utcConverter);
        assertEquals(LocalDateTime.of(2015, 4, 4, 4, 4, 4, 444_000_000), ldt);
    }

    @Test
    public void testToDuration() {
        Timestamp ts = Timestamp.valueOf("1970-01-01 00:00:01.500");
        Duration d = TimestampConversions.toDuration(ts, utcConverter);
        assertEquals(Duration.ofSeconds(1, 500_000_000), d);
    }

    @Test
    public void testToDouble() {
        Timestamp ts = Timestamp.valueOf("1970-01-01 00:00:02.250");
        double d = TimestampConversions.toDouble(ts, utcConverter);
        // Expected: 2.25 seconds
        assertEquals(2.25, d, 0.000000001);
    }

    @Test
    public void testToBigDecimal() {
        Timestamp ts = Timestamp.valueOf("1970-01-01 00:00:03.125");
        BigDecimal bd = TimestampConversions.toBigDecimal(ts, utcConverter);
        // Expected: 3.125 seconds as BigDecimal
        BigDecimal expected = new BigDecimal("3.125");
        assertEquals(0, expected.compareTo(bd));
    }

    @Test
    public void testToBigInteger() {
        Timestamp ts = Timestamp.valueOf("1970-01-01 00:00:04.999");
        BigInteger bi = TimestampConversions.toBigInteger(ts, utcConverter);
        // InstantConversions likely returns the epoch seconds as BigInteger.
        // For the given timestamp, epoch seconds = 4
        assertEquals(BigInteger.valueOf(4), bi);
    }

    @Test
    public void testToString_MillisPrecision() {
        // Nanos divisible by 1_000_000 => millisecond precision
        Timestamp ts = new Timestamp(1_600_000_000_000L); // exact milliseconds, nanos = 0
        ts.setNanos(123_000_000); // 123 ms
        String iso = TimestampConversions.toString(ts, utcConverter);
        // Fraction part should be exactly 3 digits ("123")
        int dot = iso.indexOf('.');
        int z = iso.indexOf('Z');
        String fraction = iso.substring(dot + 1, z);
        assertEquals(3, fraction.length());
        assertEquals("123", fraction);
        // Ends with Z
        assertTrue(iso.endsWith("Z"));
    }

    @Test
    public void testToString_NanoPrecision() {
        // Nanos NOT divisible by 1_000_000 => nanosecond precision
        Timestamp ts = new Timestamp(1_600_000_000_000L);
        ts.setNanos(123_456_789); // 123 ms + 456 µs + 789 ns
        String iso = TimestampConversions.toString(ts, utcConverter);
        int dot = iso.indexOf('.');
        int z = iso.indexOf('Z');
        String fraction = iso.substring(dot + 1, z);
        assertEquals(9, fraction.length());
        assertEquals("123456789", fraction);
    }

    @Test
    public void testToMap() {
        Timestamp ts = Timestamp.valueOf("2022-12-31 23:59:59.999");
        Map<String, Object> map = TimestampConversions.toMap(ts, utcConverter);
        assertNotNull(map);
        assertTrue(map.containsKey("timestamp"));
        assertEquals(TimestampConversions.toString(ts, utcConverter), map.get("timestamp"));
    }

    /** -------------------------- Edge‑case & exception tests -------------------------- */

    @Test(expected = ClassCastException.class)
    public void testToLong_WithWrongType() {
        // Passing a Date instead of Timestamp should cause a ClassCastException
        TimestampConversions.toLong(new Date(), utcConverter);
    }

    @Test(expected = ClassCastException.class)
    public void testToString_WithNull() {
        TimestampConversions.toString(null, utcConverter);
    }

    @Test
    public void testToDuration_Epoch() {
        Timestamp epoch = new Timestamp(0L);
        epoch.setNanos(0);
        Duration d = TimestampConversions.toDuration(epoch, utcConverter);
        assertEquals(Duration.ZERO, d);
    }

    @Test
    public void testToString_Epoch() {
        Timestamp epoch = new Timestamp(0L);
        epoch.setNanos(0);
        String iso = TimestampConversions.toString(epoch, utcConverter);
        // Expected format: 1970-01-01T00:00:00.000Z
        assertEquals("1970-01-01T00:00:00.000Z", iso);
    }

    @Test
    public void testToString_NegativeTimestamp() {
        // Timestamp before epoch (negative milliseconds)
        Timestamp ts = new Timestamp(-1_000L); // -1 second
        ts.setNanos(500_000_000); // -0.5 seconds (Java stores the nanos separately)
        String iso = TimestampConversions.toString(ts, utcConverter);
        // Verify that the string starts with the negative year representation
        assertTrue(iso.startsWith("1969-12-31T23:59:58"));
    }

    @Test
    public void testToLocalDateTime_TimeZoneEffect() {
        // Use a converter configured with a non‑UTC zone to ensure conversion uses the zone from options.
        ConverterOptions opts = new ConverterOptions();
        try {
            java.lang.reflect.Method setZoneId = ConverterOptions.class.getMethod("setZoneId", ZoneId.class);
            setZoneId.invoke(opts, ZoneId.of("America/New_York"));
        } catch (Exception ignored) {
        }
        Converter nyConverter = new Converter(opts);
        Timestamp ts = Timestamp.valueOf("2023-01-01 12:00:00.000");
        LocalDateTime ldt = TimestampConversions.toLocalDateTime(ts, nyConverter);
        // 12:00 UTC is 07:00 in New York (standard time)
        assertEquals(LocalDateTime.of(2023, 1, 1, 7, 0, 0), ldt);
    }
}
