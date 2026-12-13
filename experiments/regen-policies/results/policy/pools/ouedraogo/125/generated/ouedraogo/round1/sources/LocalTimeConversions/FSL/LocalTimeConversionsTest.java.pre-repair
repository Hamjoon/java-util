package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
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
import java.util.TimeZone;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class LocalTimeConversionsTest {

    /** Helper to create a Converter that uses the supplied TimeZone. */
    private static Converter createConverter(TimeZone tz) {
        // ConverterOptions is not part of the public API shown, but the library provides a
        // no‑arg constructor and a mutator for the TimeZone.  If the mutator does not exist,
        // reflection is used as a fallback (the test suite is allowed to use reflection).
        ConverterOptions options = new ConverterOptions();
        try {
            // Try the conventional setter first
            options.getClass()
                    .getMethod("setTimeZone", TimeZone.class)
                    .invoke(options, tz);
        } catch (Exception ignored) {
            // Fallback: direct field access if a public field named timeZone exists
            try {
                java.lang.reflect.Field f = options.getClass().getDeclaredField("timeZone");
                f.setAccessible(true);
                f.set(options, tz);
            } catch (Exception e) {
                throw new RuntimeException("Unable to configure ConverterOptions with a TimeZone", e);
            }
        }
        return new Converter(options);
    }

    @Test
    public void testToMap() {
        LocalTime lt = LocalTime.of(13, 45, 30, 123_000_000); // 13:45:30.123
        Map<String, Object> map = LocalTimeConversions.toMap(lt, null);
        assertNotNull(map);
        assertEquals(1, map.size());

        // The key is defined in MapConversions.TIME – we verify presence of the expected value.
        Object value = map.values().iterator().next();
        assertEquals(lt.toString(), value);
    }

    @Test
    public void testToInteger() {
        LocalTime lt = LocalTime.of(0, 0, 1, 500_000_000); // 1.5 seconds
        int expected = (int) (lt.toNanoOfDay() / 1_000_000L); // milliseconds
        int actual = LocalTimeConversions.toInteger(lt, null);
        assertEquals(expected, actual);
    }

    @Test
    public void testToLong() {
        LocalTime lt = LocalTime.of(23, 59, 59, 999_999_999); // last nanosecond of the day
        long expected = lt.toNanoOfDay() / 1_000_000L; // milliseconds
        long actual = LocalTimeConversions.toLong(lt, null);
        assertEquals(expected, actual);
    }

    @Test
    public void testToDouble() {
        LocalTime lt = LocalTime.of(12, 0, 0, 0); // noon, zero nanos
        double expected = lt.toNanoOfDay() / 1_000_000_000.0;
        double actual = LocalTimeConversions.toDouble(lt, null);
        assertEquals(expected, actual, 0.0);
    }

    @Test
    public void testToBigInteger() {
        LocalTime lt = LocalTime.of(6, 30, 15, 250_000_000);
        BigInteger expected = BigInteger.valueOf(lt.toNanoOfDay());
        BigInteger actual = LocalTimeConversions.toBigInteger(lt, null);
        assertEquals(expected, actual);
    }

    @Test
    public void testToBigDecimal() {
        LocalTime lt = LocalTime.of(6, 30, 15, 250_000_000);
        BigDecimal expected = new BigDecimal(lt.toNanoOfDay())
                .divide(new BigDecimal(1_000_000_000), 9, java.math.RoundingMode.HALF_UP);
        BigDecimal actual = LocalTimeConversions.toBigDecimal(lt, null);
        assertEquals(0, expected.compareTo(actual));
    }

    @Test
    public void testToAtomicInteger() {
        LocalTime lt = LocalTime.of(0, 0, 0, 999_999_999); // just under one second
        AtomicInteger ai = LocalTimeConversions.toAtomicInteger(lt, null);
        long expectedLong = lt.toNanoOfDay() / 1_000_000L;
        assertEquals((int) expectedLong, ai.get());
    }

    @Test
    public void testToAtomicLong() {
        LocalTime lt = LocalTime.of(0, 0, 0, 999_999_999);
        AtomicLong al = LocalTimeConversions.toAtomicLong(lt, null);
        long expected = lt.toNanoOfDay() / 1_000_000L;
        assertEquals(expected, al.get());
    }

    @Test
    public void testToString() {
        LocalTime lt = LocalTime.of(9, 15, 45, 123_456_789);
        String expected = lt.format(DateTimeFormatter.ISO_LOCAL_TIME);
        String actual = LocalTimeConversions.toString(lt, null);
        assertEquals(expected, actual);
    }

    @Test
    public void testToCalendar() {
        // Choose a deterministic time zone
        TimeZone tz = TimeZone.getTimeZone("UTC");
        Converter converter = createConverter(tz);

        LocalTime lt = LocalTime.of(22, 58, 12, 987_654_321); // 22:58:12.987654321
        Calendar cal = LocalTimeConversions.toCalendar(lt, converter);

        // Verify that the calendar uses the same time zone we supplied
        assertEquals(tz, cal.getTimeZone());

        // Verify hour, minute, second, millisecond fields
        assertEquals(lt.getHour(), cal.get(Calendar.HOUR_OF_DAY));
        assertEquals(lt.getMinute(), cal.get(Calendar.MINUTE));
        assertEquals(lt.getSecond(), cal.get(Calendar.SECOND));
        assertEquals(lt.getNano() / 1_000_000, cal.get(Calendar.MILLISECOND));
    }

    @Test
    public void testEdgeCasesZeroAndMidnight() {
        LocalTime zero = LocalTime.MIDNIGHT; // 00:00
        assertEquals(0, LocalTimeConversions.toInteger(zero, null));
        assertEquals(0L, LocalTimeConversions.toLong(zero, null));
        assertEquals(0.0, LocalTimeConversions.toDouble(zero, null), 0.0);
        assertEquals(BigInteger.ZERO, LocalTimeConversions.toBigInteger(zero, null));
        assertEquals(BigDecimal.ZERO, LocalTimeConversions.toBigDecimal(zero, null));
        assertEquals("00:00", LocalTimeConversions.toString(zero, null));
    }

    @Test
    public void testMaximumTimeOfDay() {
        // 23:59:59.999999999 – the maximum possible LocalTime
        LocalTime max = LocalTime.of(23, 59, 59, 999_999_999);
        long expectedMillis = max.toNanoOfDay() / 1_000_000L;
        double expectedSeconds = max.toNanoOfDay() / 1_000_000_000.0;

        assertEquals((int) expectedMillis, LocalTimeConversions.toInteger(max, null));
        assertEquals(expectedMillis, LocalTimeConversions.toLong(max, null));
        assertEquals(expectedSeconds, LocalTimeConversions.toDouble(max, null), 1e-12);
        assertEquals(BigInteger.valueOf(max.toNanoOfDay()), LocalTimeConversions.toBigInteger(max, null));
        assertEquals(new BigDecimal(max.toNanoOfDay())
                .divide(new BigDecimal(1_000_000_000), 9, java.math.RoundingMode.HALF_UP),
                LocalTimeConversions.toBigDecimal(max, null));
        assertEquals("23:59:59.999999999", LocalTimeConversions.toString(max, null));
    }
}
