package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.convert.MapConversions;
import org.junit.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.Map;
import java.util.TimeZone;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class LocalTimeConversionsTest {

    private final Converter utcConverter;

    public LocalTimeConversionsTest() {
        // Build a Converter with a known TimeZone (UTC) for calendar tests
        ConverterOptions options = new ConverterOptions();
        options.setTimeZone(TimeZone.getTimeZone("UTC"));
        this.utcConverter = new Converter(options);
    }

    /** Helper to create a LocalTime from a string – makes the test data more readable. */
    private static LocalTime lt(String isoTime) {
        return LocalTime.parse(isoTime, DateTimeFormatter.ISO_LOCAL_TIME);
    }

    /* -------------------------------------------------------------
     *  toMap
     * ------------------------------------------------------------- */
    @Test
    public void testToMapTypical() {
        LocalTime time = lt("12:34:56.789123456");
        Map<String, Object> map = LocalTimeConversions.toMap(time, utcConverter);

        assertEquals(1, map.size());
        assertTrue(map.containsKey(MapConversions.LOCAL_TIME));
        assertEquals(time.toString(), map.get(MapConversions.LOCAL_TIME));
    }

    @Test(expected = NullPointerException.class)
    public void testToMapNull() {
        LocalTimeConversions.toMap(null, utcConverter);
    }

    /* -------------------------------------------------------------
     *  toInteger
     * ------------------------------------------------------------- */
    @Test
    public void testToIntegerTypical() {
        LocalTime time = lt("01:23:45.123456789");
        int expected = (int) (time.toNanoOfDay() / 1_000_000L);
        assertEquals(expected, LocalTimeConversions.toInteger(time, utcConverter));
    }

    @Test
    public void testToIntegerMidnight() {
        LocalTime midnight = lt("00:00:00");
        assertEquals(0, LocalTimeConversions.toInteger(midnight, utcConverter));
    }

    @Test(expected = NullPointerException.class)
    public void testToIntegerNull() {
        LocalTimeConversions.toInteger(null, utcConverter);
    }

    /* -------------------------------------------------------------
     *  toLong
     * ------------------------------------------------------------- */
    @Test
    public void testToLongTypical() {
        LocalTime time = lt("23:59:59.999999999");
        long expected = time.toNanoOfDay() / 1_000_000L;
        assertEquals(expected, LocalTimeConversions.toLong(time, utcConverter));
    }

    @Test
    public void testToLongMidnight() {
        assertEquals(0L, LocalTimeConversions.toLong(lt("00:00:00"), utcConverter));
    }

    @Test(expected = NullPointerException.class)
    public void testToLongNull() {
        LocalTimeConversions.toLong(null, utcConverter);
    }

    /* -------------------------------------------------------------
     *  toDouble
     * ------------------------------------------------------------- */
    @Test
    public void testToDoubleTypical() {
        LocalTime time = lt("12:00:00.500000000");
        double expected = time.toNanoOfDay() / 1_000_000_000.0;
        assertEquals(expected, LocalTimeConversions.toDouble(time, utcConverter), 0.0);
    }

    @Test
    public void testToDoubleEdgeFraction() {
        LocalTime time = lt("00:00:00.000000001");
        double expected = 0.000000001;
        assertEquals(expected, LocalTimeConversions.toDouble(time, utcConverter), 1e-12);
    }

    @Test(expected = NullPointerException.class)
    public void testToDoubleNull() {
        LocalTimeConversions.toDouble(null, utcConverter);
    }

    /* -------------------------------------------------------------
     *  toBigInteger
     * ------------------------------------------------------------- */
    @Test
    public void testToBigIntegerTypical() {
        LocalTime time = lt("05:06:07.123456789");
        BigInteger expected = BigInteger.valueOf(time.toNanoOfDay());
        assertEquals(expected, LocalTimeConversions.toBigInteger(time, utcConverter));
    }

    @Test(expected = NullPointerException.class)
    public void testToBigIntegerNull() {
        LocalTimeConversions.toBigInteger(null, utcConverter);
    }

    /* -------------------------------------------------------------
     *  toBigDecimal
     * ------------------------------------------------------------- */
    @Test
    public void testToBigDecimalTypical() {
        LocalTime time = lt("08:15:30.250000000");
        BigDecimal expected = new BigDecimal(time.toNanoOfDay())
                .divide(LocalTimeConversions.BILLION, 9, java.math.RoundingMode.HALF_UP);
        assertEquals(0, expected.compareTo(LocalTimeConversions.toBigDecimal(time, utcConverter)));
    }

    @Test
    public void testToBigDecimalRounding() {
        // 0.1234567895 seconds should round up at the 9‑decimal place
        LocalTime time = lt("00:00:00.123456789");
        // add 0.000000001 to force rounding up on the 9th decimal
        time = time.plusNanos(1);
        BigDecimal expected = new BigDecimal(time.toNanoOfDay())
                .divide(LocalTimeConversions.BILLION, 9, java.math.RoundingMode.HALF_UP);
        assertEquals(0, expected.compareTo(LocalTimeConversions.toBigDecimal(time, utcConverter)));
    }

    @Test(expected = NullPointerException.class)
    public void testToBigDecimalNull() {
        LocalTimeConversions.toBigDecimal(null, utcConverter);
    }

    /* -------------------------------------------------------------
     *  toAtomicInteger
     * ------------------------------------------------------------- */
    @Test
    public void testToAtomicIntegerTypical() {
        LocalTime time = lt("00:00:01.500");
        AtomicInteger atomic = LocalTimeConversions.toAtomicInteger(time, utcConverter);
        long expectedLong = time.toNanoOfDay() / 1_000_000L;
        assertEquals((int) expectedLong, atomic.get());
    }

    @Test(expected = NullPointerException.class)
    public void testToAtomicIntegerNull() {
        LocalTimeConversions.toAtomicInteger(null, utcConverter);
    }

    /* -------------------------------------------------------------
     *  toAtomicLong
     * ------------------------------------------------------------- */
    @Test
    public void testToAtomicLongTypical() {
        LocalTime time = lt("12:34:56.789");
        AtomicLong atomic = LocalTimeConversions.toAtomicLong(time, utcConverter);
        long expected = time.toNanoOfDay() / 1_000_000L;
        assertEquals(expected, atomic.get());
    }

    @Test(expected = NullPointerException.class)
    public void testToAtomicLongNull() {
        LocalTimeConversions.toAtomicLong(null, utcConverter);
    }

    /* -------------------------------------------------------------
     *  toString
     * ------------------------------------------------------------- */
    @Test
    public void testToStringTypical() {
        LocalTime time = lt("13:14:15.160000000");
        String expected = time.format(DateTimeFormatter.ISO_LOCAL_TIME);
        assertEquals(expected, LocalTimeConversions.toString(time, utcConverter));
    }

    @Test(expected = NullPointerException.class)
    public void testToStringNull() {
        LocalTimeConversions.toString(null, utcConverter);
    }

    /* -------------------------------------------------------------
     *  toCalendar
     * ------------------------------------------------------------- */
    @Test
    public void testToCalendarTypical() {
        LocalTime time = lt("09:08:07.006005004");
        Calendar cal = LocalTimeConversions.toCalendar(time, utcConverter);

        assertEquals(TimeZone.getTimeZone("UTC"), cal.getTimeZone());
        assertEquals(time.getHour(), cal.get(Calendar.HOUR_OF_DAY));
        assertEquals(time.getMinute(), cal.get(Calendar.MINUTE));
        assertEquals(time.getSecond(), cal.get(Calendar.SECOND));
        // Milliseconds are derived from nanoseconds / 1_000_000
        int expectedMs = time.getNano() / 1_000_000;
        assertEquals(expectedMs, cal.get(Calendar.MILLISECOND));
    }

    @Test
    public void testToCalendarEdgeNanoseconds() {
        // Nanoseconds that are not an even millisecond (e.g., 123456789 ns -> 123 ms)
        LocalTime time = lt("23:59:59.123456789");
        Calendar cal = LocalTimeConversions.toCalendar(time, utcConverter);
        assertEquals(23, cal.get(Calendar.HOUR_OF_DAY));
        assertEquals(59, cal.get(Calendar.MINUTE));
        assertEquals(59, cal.get(Calendar.SECOND));
        assertEquals(123, cal.get(Calendar.MILLISECOND));
    }

    @Test(expected = NullPointerException.class)
    public void testToCalendarNull() {
        LocalTimeConversions.toCalendar(null, utcConverter);
    }
}
