package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.Test;
import static org.junit.Assert.*;

public class LocalTimeConversionsTest {

    /** Helper to create a simple Converter with default options. */
    private static Converter newDefaultConverter() {
        // ConverterOptions has a public no‑arg constructor in the library.
        // The default time‑zone is the system default.
        return new Converter(new ConverterOptions());
    }

    @Test
    public void testToMapTypical() {
        LocalTime lt = LocalTime.of(12, 34, 56, 123_000_000); // 123 ms
        Converter c = newDefaultConverter();

        Map<String, Object> map = LocalTimeConversions.toMap(lt, c);

        // The map should contain exactly one entry whose value is the LocalTime string.
        assertEquals("Map should contain exactly one entry", 1, map.size());
        Object value = map.values().iterator().next();
        assertEquals("Value should be the LocalTime string representation",
                lt.toString(), value);
    }

    @Test
    public void testToMapNull() {
        Converter c = newDefaultConverter();
        try {
            LocalTimeConversions.toMap(null, c);
            fail("Expected NullPointerException when source is null");
        } catch (NullPointerException ignored) {
        }
    }

    @Test
    public void testToIntegerTypical() {
        LocalTime lt = LocalTime.of(1, 2, 3, 4_005_006); // 4 ms 5 µs 6 ns
        Converter c = newDefaultConverter();

        int expected = (int) (lt.toNanoOfDay() / 1_000_000L);
        int actual = LocalTimeConversions.toInteger(lt, c);
        assertEquals(expected, actual);
    }

    @Test
    public void testToIntegerEdgeMax() {
        LocalTime lt = LocalTime.MAX; // 23:59:59.999999999
        Converter c = newDefaultConverter();

        int expected = (int) (lt.toNanoOfDay() / 1_000_000L);
        int actual = LocalTimeConversions.toInteger(lt, c);
        assertEquals(expected, actual);
    }

    @Test(expected = NullPointerException.class)
    public void testToIntegerNull() {
        LocalTimeConversions.toInteger(null, newDefaultConverter());
    }

    @Test
    public void testToLongTypical() {
        LocalTime lt = LocalTime.of(10, 20, 30, 400_000_000); // 400 ms
        Converter c = newDefaultConverter();

        long expected = lt.toNanoOfDay() / 1_000_000L;
        long actual = LocalTimeConversions.toLong(lt, c);
        assertEquals(expected, actual);
    }

    @Test
    public void testToLongEdgeMax() {
        LocalTime lt = LocalTime.MAX;
        Converter c = newDefaultConverter();

        long expected = lt.toNanoOfDay() / 1_000_000L;
        long actual = LocalTimeConversions.toLong(lt, c);
        assertEquals(expected, actual);
    }

    @Test(expected = NullPointerException.class)
    public void testToLongNull() {
        LocalTimeConversions.toLong(null, newDefaultConverter());
    }

    @Test
    public void testToDoubleTypical() {
        LocalTime lt = LocalTime.of(5, 6, 7, 800_000_000); // 0.8 s
        Converter c = newDefaultConverter();

        double expected = lt.toNanoOfDay() / 1_000_000_000.0;
        double actual = LocalTimeConversions.toDouble(lt, c);
        assertEquals(expected, actual, 0.0);
    }

    @Test
    public void testToDoubleFractional() {
        LocalTime lt = LocalTime.of(0, 0, 0, 123_456_789); // 0.123456789 s
        Converter c = newDefaultConverter();

        double expected = lt.toNanoOfDay() / 1_000_000_000.0;
        double actual = LocalTimeConversions.toDouble(lt, c);
        assertEquals(expected, actual, 1e-12);
    }

    @Test(expected = NullPointerException.class)
    public void testToDoubleNull() {
        LocalTimeConversions.toDouble(null, newDefaultConverter());
    }

    @Test
    public void testToBigIntegerTypical() {
        LocalTime lt = LocalTime.of(2, 3, 4, 5_000_000); // 5 ms
        Converter c = newDefaultConverter();

        BigInteger expected = BigInteger.valueOf(lt.toNanoOfDay());
        BigInteger actual = LocalTimeConversions.toBigInteger(lt, c);
        assertEquals(expected, actual);
    }

    @Test(expected = NullPointerException.class)
    public void testToBigIntegerNull() {
        LocalTimeConversions.toBigInteger(null, newDefaultConverter());
    }

    @Test
    public void testToBigDecimalTypical() {
        LocalTime lt = LocalTime.of(12, 0, 0, 123_456_789); // 12 h + 0.123456789 s
        Converter c = newDefaultConverter();

        BigDecimal expected = new BigDecimal(lt.toNanoOfDay())
                .divide(LocalTimeConversions.BILLION, 9, java.math.RoundingMode.HALF_UP);
        BigDecimal actual = LocalTimeConversions.toBigDecimal(lt, c);
        assertEquals(0, expected.compareTo(actual));
    }

    @Test
    public void testToBigDecimalRounding() {
        // 1 ns -> 0.000000001 s after scaling to 9 decimal places
        LocalTime lt = LocalTime.of(0, 0, 0, 1);
        Converter c = newDefaultConverter();

        BigDecimal expected = new BigDecimal(1)
                .divide(LocalTimeConversions.BILLION, 9, java.math.RoundingMode.HALF_UP);
        BigDecimal actual = LocalTimeConversions.toBigDecimal(lt, c);
        assertEquals(0, expected.compareTo(actual));
    }

    @Test(expected = NullPointerException.class)
    public void testToBigDecimalNull() {
        LocalTimeConversions.toBigDecimal(null, newDefaultConverter());
    }

    @Test
    public void testToAtomicIntegerTypical() {
        LocalTime lt = LocalTime.of(0, 0, 1, 0); // exactly 1 s = 1000 ms
        Converter c = newDefaultConverter();

        AtomicInteger ai = LocalTimeConversions.toAtomicInteger(lt, c);
        assertEquals(1000, ai.get());
    }

    @Test(expected = NullPointerException.class)
    public void testToAtomicIntegerNull() {
        LocalTimeConversions.toAtomicInteger(null, newDefaultConverter());
    }

    @Test
    public void testToAtomicLongTypical() {
        LocalTime lt = LocalTime.of(0, 1, 0, 0); // 1 min = 60 000 ms
        Converter c = newDefaultConverter();

        AtomicLong al = LocalTimeConversions.toAtomicLong(lt, c);
        assertEquals(60_000L, al.get());
    }

    @Test(expected = NullPointerException.class)
    public void testToAtomicLongNull() {
        LocalTimeConversions.toAtomicLong(null, newDefaultConverter());
    }

    @Test
    public void testToStringTypical() {
        LocalTime lt = LocalTime.of(13, 45, 30, 250_000_000); // 13:45:30.250
        Converter c = newDefaultConverter();

        String expected = lt.format(DateTimeFormatter.ISO_LOCAL_TIME);
        String actual = LocalTimeConversions.toString(lt, c);
        assertEquals(expected, actual);
    }

    @Test(expected = NullPointerException.class)
    public void testToStringNull() {
        LocalTimeConversions.toString(null, newDefaultConverter());
    }

    @Test
    public void testToCalendarTypical() {
        LocalTime lt = LocalTime.of(9, 15, 30, 987_654_321); // 987 ms 654 µs 321 ns
        Converter c = newDefaultConverter();

        Calendar cal = LocalTimeConversions.toCalendar(lt, c);

        // Verify each field
        assertEquals(9, cal.get(Calendar.HOUR_OF_DAY));
        assertEquals(15, cal.get(Calendar.MINUTE));
        assertEquals(30, cal.get(Calendar.SECOND));
        // Milliseconds should be the nanosecond part divided by 1_000_000
        assertEquals(987, cal.get(Calendar.MILLISECOND));

        // Verify that the Calendar's time‑zone matches the Converter's options
        assertEquals(c.getOptions().getTimeZone(), cal.getTimeZone());
    }

    @Test(expected = NullPointerException.class)
    public void testToCalendarNull() {
        LocalTimeConversions.toCalendar(null, newDefaultConverter());
    }
}
