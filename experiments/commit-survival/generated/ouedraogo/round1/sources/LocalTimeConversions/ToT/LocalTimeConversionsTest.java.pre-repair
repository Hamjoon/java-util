package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.Map;
import java.util.TimeZone;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class LocalTimeConversionsTest {

    // Helper to create a Converter with default options (system default time zone)
    private Converter createDefaultConverter() {
        // ConverterOptions is assumed to have a public no‑arg constructor.
        ConverterOptions options = new ConverterOptions();
        return new Converter(options);
    }

    @Test
    public void testToMapTypical() {
        LocalTime time = LocalTime.of(12, 34, 56, 123_456_789);
        Converter converter = createDefaultConverter();

        Map<String, Object> result = LocalTimeConversions.toMap(time, converter);

        assertNotNull(result);
        assertEquals(1, result.size());
        // The key used by the implementation is MapConversions.TIME.
        // We do not depend on the literal value of the key; we only verify that the map
        // contains the string representation of the LocalTime.
        assertTrue(result.containsValue(time.toString()));
    }

    @Test
    public void testToMapNull() {
        Converter converter = createDefaultConverter();
        try {
            LocalTimeConversions.toMap(null, converter);
            fail("Expected NullPointerException when source is null");
        } catch (NullPointerException expected) {
            // expected
        }
    }

    @Test
    public void testToIntegerTypical() {
        // 01:02:03.004005006 -> nanoseconds = 1h*3_600_000_000_000 + 2m*60_000_000_000 + 3s*1_000_000_000 + 4_005_006 ns
        LocalTime lt = LocalTime.of(1, 2, 3, 4_005_006);
        Converter converter = createDefaultConverter();

        int millis = LocalTimeConversions.toInteger(lt, converter);
        // Expected milliseconds = total nanoseconds / 1_000_000
        long expectedMillis = lt.toNanoOfDay() / 1_000_000L;
        assertEquals((int) expectedMillis, millis);
    }

    @Test
    public void testToIntegerRoundingDown() {
        // 0 nanoseconds should be 0 ms
        LocalTime lt = LocalTime.of(0, 0, 0, 999_999); // 0.999999 ms
        Converter converter = createDefaultConverter();

        int millis = LocalTimeConversions.toInteger(lt, converter);
        assertEquals(0, millis); // truncates toward zero
    }

    @Test(expected = ClassCastException.class)
    public void testToIntegerWrongType() {
        Converter converter = createDefaultConverter();
        LocalTimeConversions.toInteger("not a LocalTime", converter);
    }

    @Test
    public void testToLongTypical() {
        LocalTime lt = LocalTime.of(23, 59, 59, 999_999_999);
        Converter converter = createDefaultConverter();

        long result = LocalTimeConversions.toLong(lt, converter);
        long expected = lt.toNanoOfDay() / 1_000_000L;
        assertEquals(expected, result);
    }

    @Test
    public void testToLongZero() {
        LocalTime lt = LocalTime.MIDNIGHT;
        Converter converter = createDefaultConverter();

        assertEquals(0L, LocalTimeConversions.toLong(lt, converter));
    }

    @Test(expected = ClassCastException.class)
    public void testToLongWrongType() {
        Converter converter = createDefaultConverter();
        LocalTimeConversions.toLong(12345, converter);
    }

    @Test
    public void testToDoubleTypical() {
        LocalTime lt = LocalTime.of(0, 0, 1, 500_000_000); // 1.5 seconds
        Converter converter = createDefaultConverter();

        double result = LocalTimeConversions.toDouble(lt, converter);
        double expected = lt.toNanoOfDay() / 1_000_000_000.0;
        assertEquals(expected, result, 0.0);
    }

    @Test
    public void testToDoublePrecision() {
        LocalTime lt = LocalTime.of(0, 0, 0, 1); // 1 nanosecond
        Converter converter = createDefaultConverter();

        double result = LocalTimeConversions.toDouble(lt, converter);
        assertEquals(0.000000001, result, 1e-12);
    }

    @Test(expected = ClassCastException.class)
    public void testToDoubleWrongType() {
        Converter converter = createDefaultConverter();
        LocalTimeConversions.toDouble(new Object(), converter);
    }

    @Test
    public void testToBigIntegerTypical() {
        LocalTime lt = LocalTime.of(12, 0, 0, 0);
        Converter converter = createDefaultConverter();

        BigInteger result = LocalTimeConversions.toBigInteger(lt, converter);
        assertEquals(BigInteger.valueOf(lt.toNanoOfDay()), result);
    }

    @Test
    public void testToBigIntegerZero() {
        LocalTime lt = LocalTime.MIDNIGHT;
        Converter converter = createDefaultConverter();

        assertEquals(BigInteger.ZERO, LocalTimeConversions.toBigInteger(lt, converter));
    }

    @Test(expected = ClassCastException.class)
    public void testToBigIntegerWrongType() {
        Converter converter = createDefaultConverter();
        LocalTimeConversions.toBigInteger(Boolean.TRUE, converter);
    }

    @Test
    public void testToBigDecimalTypical() {
        LocalTime lt = LocalTime.of(0, 0, 2, 250_000_000); // 2.25 seconds
        Converter converter = createDefaultConverter();

        BigDecimal result = LocalTimeConversions.toBigDecimal(lt, converter);
        BigDecimal expected = new BigDecimal(lt.toNanoOfDay())
                .divide(LocalTimeConversions.BILLION, 9, java.math.RoundingMode.HALF_UP);
        assertEquals(0, expected.compareTo(result));
        // also verify scale is exactly 9 as per division call
        assertThat(result.scale(), is(9));
    }

    @Test
    public void testToBigDecimalRounding() {
        // 1 nanosecond -> 0.000000001 seconds, scale 9
        LocalTime lt = LocalTime.of(0, 0, 0, 1);
        Converter converter = createDefaultConverter();

        BigDecimal result = LocalTimeConversions.toBigDecimal(lt, converter);
        assertEquals(new BigDecimal("0.000000001"), result);
    }

    @Test(expected = ClassCastException.class)
    public void testToBigDecimalWrongType() {
        Converter converter = createDefaultConverter();
        LocalTimeConversions.toBigDecimal(new Object(), converter);
    }

    @Test
    public void testToAtomicIntegerTypical() {
        LocalTime lt = LocalTime.of(0, 0, 0, 2_000_000); // 2 ms
        Converter converter = createDefaultConverter();

        AtomicInteger ai = LocalTimeConversions.toAtomicInteger(lt, converter);
        assertEquals(2, ai.intValue());
    }

    @Test
    public void testToAtomicIntegerOverflow() {
        // Use a time that exceeds Integer.MAX_VALUE milliseconds (≈ 24 days) – not possible with a single day,
        // so we test the highest possible value within a day (23:59:59.999)
        LocalTime lt = LocalTime.of(23, 59, 59, 999_000_000);
        Converter converter = createDefaultConverter();

        AtomicInteger ai = LocalTimeConversions.toAtomicInteger(lt, converter);
        int expected = (int) (lt.toNanoOfDay() / 1_000_000L);
        assertEquals(expected, ai.intValue());
    }

    @Test(expected = ClassCastException.class)
    public void testToAtomicIntegerWrongType() {
        Converter converter = createDefaultConverter();
        LocalTimeConversions.toAtomicInteger("bad", converter);
    }

    @Test
    public void testToAtomicLongTypical() {
        LocalTime lt = LocalTime.of(12, 0, 0, 0);
        Converter converter = createDefaultConverter();

        AtomicLong al = LocalTimeConversions.toAtomicLong(lt, converter);
        long expected = lt.toNanoOfDay() / 1_000_000L;
        assertEquals(expected, al.longValue());
    }

    @Test(expected = ClassCastException.class)
    public void testToAtomicLongWrongType() {
        Converter converter = createDefaultConverter();
        LocalTimeConversions.toAtomicLong(null, converter);
    }

    @Test
    public void testToStringTypical() {
        LocalTime lt = LocalTime.of(9, 8, 7, 654_321_000);
        Converter converter = createDefaultConverter();

        String result = LocalTimeConversions.toString(lt, converter);
        // ISO_LOCAL_TIME prints fraction only if non‑zero
        assertEquals(lt.format(DateTimeFormatter.ISO_LOCAL_TIME), result);
    }

    @Test
    public void testToStringMidnight() {
        LocalTime lt = LocalTime.MIDNIGHT;
        Converter converter = createDefaultConverter();

        String result = LocalTimeConversions.toString(lt, converter);
        assertEquals("00:00", result);
    }

    @Test(expected = ClassCastException.class)
    public void testToStringWrongType() {
        Converter converter = createDefaultConverter();
        LocalTimeConversions.toString(42, converter);
    }

    @Test
    public void testToCalendarTypical() {
        LocalTime lt = LocalTime.of(15, 30, 45, 123_456_789); // 123 ms
        Converter converter = createDefaultConverter();
        TimeZone tz = converter.getOptions().getTimeZone();

        Calendar cal = LocalTimeConversions.toCalendar(lt, converter);

        assertNotNull(cal);
        assertEquals(tz, cal.getTimeZone());
        assertEquals(15, cal.get(Calendar.HOUR_OF_DAY));
        assertEquals(30, cal.get(Calendar.MINUTE));
        assertEquals(45, cal.get(Calendar.SECOND));
        assertEquals(123, cal.get(Calendar.MILLISECOND));
    }

    @Test
    public void testToCalendarZeroMillis() {
        LocalTime lt = LocalTime.of(0, 0, 0, 0);
        Converter converter = createDefaultConverter();

        Calendar cal = LocalTimeConversions.toCalendar(lt, converter);
        assertEquals(0, cal.get(Calendar.HOUR_OF_DAY));
        assertEquals(0, cal.get(Calendar.MINUTE));
        assertEquals(0, cal.get(Calendar.SECOND));
        assertEquals(0, cal.get(Calendar.MILLISECOND));
    }

    @Test(expected = ClassCastException.class)
    public void testToCalendarWrongType() {
        Converter converter = createDefaultConverter();
        LocalTimeConversions.toCalendar(new Object(), converter);
    }

    @Test
    public void testNullInputAllMethods() {
        Converter converter = createDefaultConverter();

        // Helper method to assert NullPointerException for each conversion method
        Class<?> clazz = LocalTimeConversions.class;
        String[] methodNames = {
                "toMap", "toInteger", "toLong", "toDouble",
                "toBigInteger", "toBigDecimal", "toAtomicInteger",
                "toAtomicLong", "toString", "toCalendar"
        };
        for (String name : methodNames) {
            try {
                clazz.getDeclaredMethod(name, Object.class, Converter.class)
                        .invoke(null, null, converter);
                fail("Expected NullPointerException from " + name);
            } catch (Exception e) {
                // InvocationTargetException wraps the real exception
                Throwable cause = e.getCause();
                assertTrue(name + " should throw NPE", cause instanceof NullPointerException);
            }
        }
    }
}
