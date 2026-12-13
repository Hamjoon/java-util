package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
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

    /** Helper to create a Converter with default options (system time‑zone). */
    private Converter newDefaultConverter() {
        // Assuming ConverterOptions has a no‑arg constructor that sets the default TimeZone.
        return new Converter(new ConverterOptions());
    }

    // ------------------------------------------------------------------------
    //  List of public (package‑private static) methods in LocalTimeConversions
    // ------------------------------------------------------------------------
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

    // ------------------------------------------------------------------------
    //  Basic functionality tests
    // ------------------------------------------------------------------------

    @Test
    public void testToMap_basic() {
        Converter conv = newDefaultConverter();
        LocalTime lt = LocalTime.of(12, 34, 56, 123_456_789);
        Map<String, Object> map = LocalTimeConversions.toMap(lt, conv);
        assertNotNull(map);
        assertEquals(1, map.size());
        // The key used by the implementation is MapConversions.TIME; we verify the value only.
        assertEquals(lt.toString(), map.values().iterator().next());
    }

    @Test
    public void testToInteger_basic() {
        Converter conv = newDefaultConverter();
        LocalTime lt = LocalTime.of(01, 02, 03, 456_000_000); // 1h2m3s + 456ms
        int expected = (int) (lt.toNanoOfDay() / 1_000_000L);
        assertEquals(expected, LocalTimeConversions.toInteger(lt, conv));
    }

    @Test
    public void testToLong_basic() {
        Converter conv = newDefaultConverter();
        LocalTime lt = LocalTime.of(23, 59, 59, 999_999_999);
        long expected = lt.toNanoOfDay() / 1_000_000L;
        assertEquals(expected, LocalTimeConversions.toLong(lt, conv));
    }

    @Test
    public void testToDouble_basic() {
        Converter conv = newDefaultConverter();
        LocalTime lt = LocalTime.of(12, 30, 15, 250_000_000); // 12:30:15.250
        double expected = lt.toNanoOfDay() / 1_000_000_000.0;
        assertEquals(expected, LocalTimeConversions.toDouble(lt, conv), 1e-12);
    }

    @Test
    public void testToBigInteger_basic() {
        Converter conv = newDefaultConverter();
        LocalTime lt = LocalTime.of(00, 00, 01, 0);
        BigInteger expected = BigInteger.valueOf(lt.toNanoOfDay());
        assertEquals(expected, LocalTimeConversions.toBigInteger(lt, conv));
    }

    @Test
    public void testToBigDecimal_basic() {
        Converter conv = newDefaultConverter();
        LocalTime lt = LocalTime.of(01, 00, 00, 123_456_789);
        BigDecimal expected = new BigDecimal(lt.toNanoOfDay())
                .divide(LocalTimeConversions.BILLION, 9, java.math.RoundingMode.HALF_UP);
        assertEquals(0, expected.compareTo(LocalTimeConversions.toBigDecimal(lt, conv)));
    }

    @Test
    public void testToAtomicInteger_basic() {
        Converter conv = newDefaultConverter();
        LocalTime lt = LocalTime.of(00, 00, 00, 500_000_000); // 0.5 seconds
        AtomicInteger ai = LocalTimeConversions.toAtomicInteger(lt, conv);
        long expected = lt.toNanoOfDay() / 1_000_000L;
        assertEquals((int) expected, ai.get());
    }

    @Test
    public void testToAtomicLong_basic() {
        Converter conv = newDefaultConverter();
        LocalTime lt = LocalTime.of(10, 20, 30, 400_000_000);
        AtomicLong al = LocalTimeConversions.toAtomicLong(lt, conv);
        long expected = lt.toNanoOfDay() / 1_000_000L;
        assertEquals(expected, al.get());
    }

    @Test
    public void testToString_basic() {
        Converter conv = newDefaultConverter();
        LocalTime lt = LocalTime.of(09, 08, 07, 654_321_000);
        String expected = lt.format(DateTimeFormatter.ISO_LOCAL_TIME);
        assertEquals(expected, LocalTimeConversions.toString(lt, conv));
    }

    @Test
    public void testToCalendar_basic() {
        Converter conv = newDefaultConverter();
        LocalTime lt = LocalTime.of(15, 45, 30, 250_000_000);
        Calendar cal = LocalTimeConversions.toCalendar(lt, conv);
        assertEquals(lt.getHour(), cal.get(Calendar.HOUR_OF_DAY));
        assertEquals(lt.getMinute(), cal.get(Calendar.MINUTE));
        assertEquals(lt.getSecond(), cal.get(Calendar.SECOND));
        assertEquals(lt.getNano() / 1_000_000, cal.get(Calendar.MILLISECOND));

        // Verify the calendar uses the same time‑zone as the ConverterOptions
        TimeZone expectedTZ = conv.getOptions().getTimeZone();
        assertEquals(expectedTZ, cal.getTimeZone());
    }

    // ------------------------------------------------------------------------
    //  Edge‑case and exception tests
    // ------------------------------------------------------------------------

    @Test
    public void testMidnightConversions() {
        Converter conv = newDefaultConverter();
        LocalTime midnight = LocalTime.MIDNIGHT; // 00:00

        assertEquals(0, LocalTimeConversions.toInteger(midnight, conv));
        assertEquals(0L, LocalTimeConversions.toLong(midnight, conv));
        assertEquals(0.0, LocalTimeConversions.toDouble(midnight, conv), 0.0);
        assertEquals(BigInteger.ZERO, LocalTimeConversions.toBigInteger(midnight, conv));
        assertEquals(BigDecimal.ZERO, LocalTimeConversions.toBigDecimal(midnight, conv));
        assertEquals("00:00", LocalTimeConversions.toString(midnight, conv));
        Calendar cal = LocalTimeConversions.toCalendar(midnight, conv);
        assertEquals(0, cal.get(Calendar.HOUR_OF_DAY));
        assertEquals(0, cal.get(Calendar.MINUTE));
        assertEquals(0, cal.get(Calendar.SECOND));
        assertEquals(0, cal.get(Calendar.MILLISECOND));
    }

    @Test
    public void testMaximumTimeConversions() {
        Converter conv = newDefaultConverter();
        // 23:59:59.999999999 – the greatest possible LocalTime
        LocalTime max = LocalTime.of(23, 59, 59, 999_999_999);

        // toInteger will overflow – we verify the defined behaviour (casting to int)
        long expectedLong = max.toNanoOfDay() / 1_000_000L;
        int expectedInt = (int) expectedLong;
        assertEquals(expectedInt, LocalTimeConversions.toInteger(max, conv));

        assertEquals(expectedLong, LocalTimeConversions.toLong(max, conv));
        double expectedDouble = max.toNanoOfDay() / 1_000_000_000.0;
        assertEquals(expectedDouble, LocalTimeConversions.toDouble(max, conv), 1e-12);
        assertEquals(BigInteger.valueOf(max.toNanoOfDay()), LocalTimeConversions.toBigInteger(max, conv));

        BigDecimal expectedBD = new BigDecimal(max.toNanoOfDay())
                .divide(LocalTimeConversions.BILLION, 9, java.math.RoundingMode.HALF_UP);
        assertEquals(0, expectedBD.compareTo(LocalTimeConversions.toBigDecimal(max, conv)));
    }

    @Test(expected = NullPointerException.class)
    public void testToMap_nullInput() {
        Converter conv = newDefaultConverter();
        LocalTimeConversions.toMap(null, conv);
    }

    @Test(expected = NullPointerException.class)
    public void testToInteger_nullInput() {
        Converter conv = newDefaultConverter();
        LocalTimeConversions.toInteger(null, conv);
    }

    @Test(expected = NullPointerException.class)
    public void testToLong_nullInput() {
        Converter conv = newDefaultConverter();
        LocalTimeConversions.toLong(null, conv);
    }

    @Test(expected = NullPointerException.class)
    public void testToDouble_nullInput() {
        Converter conv = newDefaultConverter();
        LocalTimeConversions.toDouble(null, conv);
    }

    @Test(expected = NullPointerException.class)
    public void testToBigInteger_nullInput() {
        Converter conv = newDefaultConverter();
        LocalTimeConversions.toBigInteger(null, conv);
    }

    @Test(expected = NullPointerException.class)
    public void testToBigDecimal_nullInput() {
        Converter conv = newDefaultConverter();
        LocalTimeConversions.toBigDecimal(null, conv);
    }

    @Test(expected = NullPointerException.class)
    public void testToAtomicInteger_nullInput() {
        Converter conv = newDefaultConverter();
        LocalTimeConversions.toAtomicInteger(null, conv);
    }

    @Test(expected = NullPointerException.class)
    public void testToAtomicLong_nullInput() {
        Converter conv = newDefaultConverter();
        LocalTimeConversions.toAtomicLong(null, conv);
    }

    @Test(expected = NullPointerException.class)
    public void testToString_nullInput() {
        Converter conv = newDefaultConverter();
        LocalTimeConversions.toString(null, conv);
    }

    @Test(expected = NullPointerException.class)
    public void testToCalendar_nullInput() {
        Converter conv = newDefaultConverter();
        LocalTimeConversions.toCalendar(null, conv);
    }

    @Test
    public void testToCalendar_withDifferentTimeZone() {
        // Create a ConverterOptions that uses a non‑default time‑zone.
        ConverterOptions options = new ConverterOptions();
        options.setTimeZone(TimeZone.getTimeZone("GMT+5"));
        Converter conv = new Converter(options);

        LocalTime lt = LocalTime.of(08, 15, 30, 0);
        Calendar cal = LocalTimeConversions.toCalendar(lt, conv);
        assertEquals(TimeZone.getTimeZone("GMT+5"), cal.getTimeZone());
        assertEquals(lt.getHour(), cal.get(Calendar.HOUR_OF_DAY));
        assertEquals(lt.getMinute(), cal.get(Calendar.MINUTE));
        assertEquals(lt.getSecond(), cal.get(Calendar.SECOND));
        assertEquals(0, cal.get(Calendar.MILLISECOND));
    }
}
