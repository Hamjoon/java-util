package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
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

    /* ----------------------------------------------------------------------
     *  List of public (package‑private static) methods in LocalTimeConversions
     * ---------------------------------------------------------------------- */
    // static Map<String,Object> toMap(Object from, Converter converter)
    // static int toInteger(Object from, Converter converter)
    // static long toLong(Object from, Converter converter)
    // static double toDouble(Object from, Converter converter)
    // static BigInteger toBigInteger(Object from, Converter converter)
    // static BigDecimal toBigDecimal(Object from, Converter converter)
    // static AtomicInteger toAtomicInteger(Object from, Converter converter)
    // static AtomicLong toAtomicLong(Object from, Converter converter)
    // static String toString(Object from, Converter converter)
    // static Calendar toCalendar(Object from, Converter converter)

    /* ----------------------------------------------------------------------
     *  Helper to create a minimal real Converter instance.
     *  The real Converter class requires a ConverterOptions object; we use the
     *  default constructor (its implementation is not shown here) which
     *  provides a usable instance for the conversion methods.
     * ---------------------------------------------------------------------- */
    private static Converter createDefaultConverter() {
        // Assuming ConverterOptions has a public no‑arg constructor.
        return new Converter(new ConverterOptions());
    }

    /* ----------------------------------------------------------------------
     *  Basic functionality tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testToMapBasic() {
        Converter converter = createDefaultConverter();
        LocalTime lt = LocalTime.of(13, 45, 30, 123_000_000); // 13:45:30.123
        Map<String, Object> map = LocalTimeConversions.toMap(lt, converter);

        assertNotNull(map);
        assertEquals(1, map.size());
        // The map should contain the string representation of the LocalTime.
        assertEquals(lt.toString(), map.values().iterator().next());
    }

    @Test
    public void testToIntegerBasic() {
        Converter converter = createDefaultConverter();
        LocalTime lt = LocalTime.of(01, 02, 03, 456_000_000); // 01:02:03.456
        int expected = (int) (lt.toNanoOfDay() / 1_000_000L);
        assertEquals(expected, LocalTimeConversions.toInteger(lt, converter));
    }

    @Test
    public void testToLongBasic() {
        Converter converter = createDefaultConverter();
        LocalTime lt = LocalTime.of(23, 59, 59, 999_000_000); // 23:59:59.999
        long expected = lt.toNanoOfDay() / 1_000_000L;
        assertEquals(expected, LocalTimeConversions.toLong(lt, converter));
    }

    @Test
    public void testToDoubleBasic() {
        Converter converter = createDefaultConverter();
        LocalTime lt = LocalTime.of(12, 0, 0, 0); // noon
        double expected = lt.toNanoOfDay() / 1_000_000_000.0;
        assertEquals(expected, LocalTimeConversions.toDouble(lt, converter), 0.0);
    }

    @Test
    public void testToBigIntegerBasic() {
        Converter converter = createDefaultConverter();
        LocalTime lt = LocalTime.of(00, 00, 01, 0); // one second after midnight
        BigInteger expected = BigInteger.valueOf(lt.toNanoOfDay());
        assertEquals(expected, LocalTimeConversions.toBigInteger(lt, converter));
    }

    @Test
    public void testToBigDecimalBasic() {
        Converter converter = createDefaultConverter();
        LocalTime lt = LocalTime.of(00, 00, 01, 500_000_000); // 1.5 seconds
        BigDecimal expected = new BigDecimal(lt.toNanoOfDay())
                .divide(LocalTimeConversions.BILLION, 9, java.math.RoundingMode.HALF_UP);
        assertEquals(0, expected.compareTo(LocalTimeConversions.toBigDecimal(lt, converter)));
    }

    @Test
    public void testToAtomicIntegerBasic() {
        Converter converter = createDefaultConverter();
        LocalTime lt = LocalTime.of(00, 00, 00, 0);
        AtomicInteger ai = LocalTimeConversions.toAtomicInteger(lt, converter);
        assertEquals(0, ai.get());
    }

    @Test
    public void testToAtomicLongBasic() {
        Converter converter = createDefaultConverter();
        LocalTime lt = LocalTime.of(00, 00, 00, 0);
        AtomicLong al = LocalTimeConversions.toAtomicLong(lt, converter);
        assertEquals(0L, al.get());
    }

    @Test
    public void testToStringBasic() {
        Converter converter = createDefaultConverter();
        LocalTime lt = LocalTime.of(9, 8, 7, 654_321_000);
        String expected = lt.format(DateTimeFormatter.ISO_LOCAL_TIME);
        assertEquals(expected, LocalTimeConversions.toString(lt, converter));
    }

    @Test
    public void testToCalendarBasic() {
        Converter converter = createDefaultConverter();
        LocalTime lt = LocalTime.of(15, 30, 45, 250_000_000); // 15:30:45.250
        Calendar cal = LocalTimeConversions.toCalendar(lt, converter);

        assertEquals(lt.getHour(), cal.get(Calendar.HOUR_OF_DAY));
        assertEquals(lt.getMinute(), cal.get(Calendar.MINUTE));
        assertEquals(lt.getSecond(), cal.get(Calendar.SECOND));
        assertEquals(lt.getNano() / 1_000_000, cal.get(Calendar.MILLISECOND));
    }

    /* ----------------------------------------------------------------------
     *  Edge‑case / exception tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testToIntegerOverflow() {
        Converter converter = createDefaultConverter();
        // 23:59:59.999999999 – the maximum nanosecond‑of‑day value.
        LocalTime max = LocalTime.of(23, 59, 59, 999_999_999);
        long millis = max.toNanoOfDay() / 1_000_000L; // > Integer.MAX_VALUE
        int expected = (int) millis;                 // overflow behavior
        assertEquals(expected, LocalTimeConversions.toInteger(max, converter));
    }

    @Test
    public void testToLongMaximum() {
        Converter converter = createDefaultConverter();
        LocalTime max = LocalTime.of(23, 59, 59, 999_999_999);
        long expected = max.toNanoOfDay() / 1_000_000L;
        assertEquals(expected, LocalTimeConversions.toLong(max, converter));
    }

    @Test
    public void testToDoublePrecision() {
        Converter converter = createDefaultConverter();
        LocalTime lt = LocalTime.of(00, 00, 00, 1); // 1 nanosecond
        double expected = 1.0 / 1_000_000_000.0;
        assertEquals(expected, LocalTimeConversions.toDouble(lt, converter), 1e-12);
    }

    @Test
    public void testToBigDecimalScale() {
        Converter converter = createDefaultConverter();
        LocalTime lt = LocalTime.of(00, 00, 00, 1); // 1 nanosecond = 0.000000001 seconds
        BigDecimal result = LocalTimeConversions.toBigDecimal(lt, converter);
        assertEquals(new BigDecimal("0.000000001"), result);
    }

    @Test(expected = NullPointerException.class)
    public void testToMapNullInput() {
        Converter converter = createDefaultConverter();
        LocalTimeConversions.toMap(null, converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToIntegerNullInput() {
        Converter converter = createDefaultConverter();
        LocalTimeConversions.toInteger(null, converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToLongNullInput() {
        Converter converter = createDefaultConverter();
        LocalTimeConversions.toLong(null, converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToDoubleNullInput() {
        Converter converter = createDefaultConverter();
        LocalTimeConversions.toDouble(null, converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToBigIntegerNullInput() {
        Converter converter = createDefaultConverter();
        LocalTimeConversions.toBigInteger(null, converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToBigDecimalNullInput() {
        Converter converter = createDefaultConverter();
        LocalTimeConversions.toBigDecimal(null, converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToAtomicIntegerNullInput() {
        Converter converter = createDefaultConverter();
        LocalTimeConversions.toAtomicInteger(null, converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToAtomicLongNullInput() {
        Converter converter = createDefaultConverter();
        LocalTimeConversions.toAtomicLong(null, converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToStringNullInput() {
        Converter converter = createDefaultConverter();
        LocalTimeConversions.toString(null, converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToCalendarNullInput() {
        Converter converter = createDefaultConverter();
        LocalTimeConversions.toCalendar(null, converter);
    }
}
