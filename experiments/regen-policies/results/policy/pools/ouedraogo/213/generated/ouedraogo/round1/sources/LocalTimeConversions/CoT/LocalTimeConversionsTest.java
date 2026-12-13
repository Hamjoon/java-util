package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class LocalTimeConversionsTest {

    /** Helper to create a default Converter (options are not used except for time‑zone). */
    private Converter createConverter() {
        return new Converter(new ConverterOptions());
    }

    /* -------------------------------------------------
     *  Basic functionality tests for each conversion method
     * ------------------------------------------------- */

    @Test
    public void testToMap() {
        LocalTime lt = LocalTime.of(12, 34, 56, 123_456_789);
        Converter conv = createConverter();

        Map<String, Object> map = LocalTimeConversions.toMap(lt, conv);
        assertNotNull(map);
        assertEquals(1, map.size());
        assertEquals(lt.toString(), map.get(MapConversions.LOCAL_TIME));
    }

    @Test
    public void testToInteger() {
        LocalTime lt = LocalTime.of(01, 02, 03, 456_000_000); // 1h2m3s + 456ms
        Converter conv = createConverter();

        int millis = LocalTimeConversions.toInteger(lt, conv);
        long expected = lt.toNanoOfDay() / 1_000_000L;
        assertEquals((int) expected, millis);
    }

    @Test
    public void testToLong() {
        LocalTime lt = LocalTime.of(23, 59, 59, 999_000_000); // last ms of the day
        Converter conv = createConverter();

        long millis = LocalTimeConversions.toLong(lt, conv);
        long expected = lt.toNanoOfDay() / 1_000_000L;
        assertEquals(expected, millis);
    }

    @Test
    public void testToDouble() {
        LocalTime lt = LocalTime.of(06, 30, 15, 250_000_000); // 6:30:15.250
        Converter conv = createConverter();

        double seconds = LocalTimeConversions.toDouble(lt, conv);
        double expected = lt.toNanoOfDay() / 1_000_000_000.0;
        assertEquals(expected, seconds, 0.000000001);
    }

    @Test
    public void testToBigInteger() {
        LocalTime lt = LocalTime.of(12, 0, 0, 0);
        Converter conv = createConverter();

        BigInteger bi = LocalTimeConversions.toBigInteger(lt, conv);
        assertEquals(BigInteger.valueOf(lt.toNanoOfDay()), bi);
    }

    @Test
    public void testToBigDecimal() {
        LocalTime lt = LocalTime.of(12, 0, 0, 123_456_789); // 0.123456789 seconds
        Converter conv = createConverter();

        BigDecimal bd = LocalTimeConversions.toBigDecimal(lt, conv);
        BigDecimal expected = new BigDecimal(lt.toNanoOfDay())
                .divide(LocalTimeConversions.BILLION, 9, java.math.RoundingMode.HALF_UP);
        assertEquals(0, expected.compareTo(bd));
    }

    @Test
    public void testToAtomicInteger() {
        LocalTime lt = LocalTime.of(02, 0, 0, 0); // 2 hours = 7_200_000 ms
        Converter conv = createConverter();

        AtomicInteger ai = LocalTimeConversions.toAtomicInteger(lt, conv);
        assertEquals((int) LocalTimeConversions.toLong(lt, conv), ai.get());
    }

    @Test
    public void testToAtomicLong() {
        LocalTime lt = LocalTime.of(02, 0, 0, 0);
        Converter conv = createConverter();

        AtomicLong al = LocalTimeConversions.toAtomicLong(lt, conv);
        assertEquals(LocalTimeConversions.toLong(lt, conv), al.get());
    }

    @Test
    public void testToString() {
        LocalTime lt = LocalTime.of(15, 45, 30, 0);
        Converter conv = createConverter();

        String s = LocalTimeConversions.toString(lt, conv);
        assertEquals(lt.format(DateTimeFormatter.ISO_LOCAL_TIME), s);
    }

    @Test
    public void testToCalendar() {
        LocalTime lt = LocalTime.of(10, 20, 30, 400_000_000); // 400 ms
        Converter conv = createConverter();

        Calendar cal = LocalTimeConversions.toCalendar(lt, conv);
        assertEquals(lt.getHour(), cal.get(Calendar.HOUR_OF_DAY));
        assertEquals(lt.getMinute(), cal.get(Calendar.MINUTE));
        assertEquals(lt.getSecond(), cal.get(Calendar.SECOND));
        assertEquals(lt.getNano() / 1_000_000, cal.get(Calendar.MILLISECOND));
    }

    /* -------------------------------------------------
     *  Edge‑case and exception tests
     * ------------------------------------------------- */

    @Test
    public void testToIntegerAtMidnight() {
        LocalTime midnight = LocalTime.MIDNIGHT;
        Converter conv = createConverter();

        int millis = LocalTimeConversions.toInteger(midnight, conv);
        assertEquals(0, millis);
    }

    @Test
    public void testToIntegerAtEndOfDay() {
        // 23:59:59.999999999 – the very last nanosecond of a day
        LocalTime endOfDay = LocalTime.of(23, 59, 59, 999_999_999);
        Converter conv = createConverter();

        int millis = LocalTimeConversions.toInteger(endOfDay, conv);
        // Expected milliseconds = 86_399_999 (because the last nanosecond does not make a full ms)
        long expectedMillis = endOfDay.toNanoOfDay() / 1_000_000L;
        assertEquals((int) expectedMillis, millis);
    }

    @Test
    public void testToBigDecimalRounding() {
        // Choose a time where nanoseconds are not an exact multiple of 1_000_000_000
        LocalTime lt = LocalTime.of(0, 0, 0, 1); // 1 nanosecond
        Converter conv = createConverter();

        BigDecimal bd = LocalTimeConversions.toBigDecimal(lt, conv);
        // 1 nanosecond = 0.000000001 seconds, rounded to 9 decimal places = exactly 0.000000001
        assertEquals(new BigDecimal("0.000000001"), bd);
    }

    @Test(expected = NullPointerException.class)
    public void testNullInputThrowsNPE() {
        Converter conv = createConverter();
        LocalTimeConversions.toLong(null, conv);
    }

    @Test(expected = ClassCastException.class)
    public void testInvalidTypeThrowsClassCastException() {
        Converter conv = createConverter();
        // Pass a String instead of a LocalTime – the internal cast should fail.
        LocalTimeConversions.toString("not a LocalTime", conv);
    }
}
