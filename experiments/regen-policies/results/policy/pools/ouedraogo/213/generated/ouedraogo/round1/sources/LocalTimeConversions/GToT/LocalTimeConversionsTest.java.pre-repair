package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import org.junit.Before;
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
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.mockito.Mockito.*;

public class LocalTimeConversionsTest {

    private Converter converter;
    private ConverterOptions options;

    @Before
    public void setUp() {
        // Create a mock ConverterOptions that returns the default time‑zone.
        options = mock(ConverterOptions.class);
        when(options.getTimeZone()).thenReturn(TimeZone.getDefault());

        // Build a real Converter using the mocked options.
        converter = new Converter(options);
    }

    /* -----------------------------------------------------------------------
     *  Extraction of public (package‑private static) methods and their signatures
     * -----------------------------------------------------------------------
     *
     *   static Map<String,Object> toMap(Object from, Converter converter)
     *   static int              toInteger(Object from, Converter converter)
     *   static long             toLong(Object from, Converter converter)
     *   static double           toDouble(Object from, Converter converter)
     *   static BigInteger       toBigInteger(Object from, Converter converter)
     *   static BigDecimal       toBigDecimal(Object from, Converter converter)
     *   static AtomicInteger    toAtomicInteger(Object from, Converter converter)
     *   static AtomicLong       toAtomicLong(Object from, Converter converter)
     *   static String           toString(Object from, Converter converter)
     *   static Calendar         toCalendar(Object from, Converter converter)
     *
     */

    /* -----------------------------------------------------------------------
     *  Basic functionality tests (one per method)
     * ----------------------------------------------------------------------- */

    @Test
    public void testToMapBasic() {
        LocalTime lt = LocalTime.of(12, 34, 56, 123_000_000); // 12:34:56.123
        Map<String, Object> map = LocalTimeConversions.toMap(lt, converter);
        assertThat(map.size(), is(1));
        // The key is defined in MapConversions.LOCAL_TIME – we don't know its literal,
        // but we can assert the single value equals lt.toString().
        Object value = map.values().iterator().next();
        assertEquals(lt.toString(), value);
    }

    @Test
    public void testToIntegerBasic() {
        LocalTime lt = LocalTime.of(01, 02, 03, 456_000_000); // 01:02:03.456
        int expected = (int) (lt.toNanoOfDay() / 1_000_000L); // milliseconds of day
        assertEquals(expected, LocalTimeConversions.toInteger(lt, converter));
    }

    @Test
    public void testToLongBasic() {
        LocalTime lt = LocalTime.of(23, 59, 59, 999_000_000);
        long expected = lt.toNanoOfDay() / 1_000_000L;
        assertEquals(expected, LocalTimeConversions.toLong(lt, converter));
    }

    @Test
    public void testToDoubleBasic() {
        LocalTime lt = LocalTime.of(00, 00, 00, 500_000_000); // half a second
        double expected = lt.toNanoOfDay() / 1_000_000_000.0;
        assertEquals(expected, LocalTimeConversions.toDouble(lt, converter), 0.0);
    }

    @Test
    public void testToBigIntegerBasic() {
        LocalTime lt = LocalTime.of(12, 0, 0, 0);
        BigInteger expected = BigInteger.valueOf(lt.toNanoOfDay());
        assertEquals(expected, LocalTimeConversions.toBigInteger(lt, converter));
    }

    @Test
    public void testToBigDecimalBasic() {
        LocalTime lt = LocalTime.of(12, 0, 0, 0);
        BigDecimal expected = new BigDecimal(lt.toNanoOfDay())
                .divide(LocalTimeConversions.BILLION, 9, java.math.RoundingMode.HALF_UP);
        assertEquals(0, expected.compareTo(LocalTimeConversions.toBigDecimal(lt, converter)));
    }

    @Test
    public void testToAtomicIntegerBasic() {
        LocalTime lt = LocalTime.of(00, 00, 01, 0); // 1 second = 1000 ms
        AtomicInteger ai = LocalTimeConversions.toAtomicInteger(lt, converter);
        assertEquals(1000, ai.get());
    }

    @Test
    public void testToAtomicLongBasic() {
        LocalTime lt = LocalTime.of(00, 01, 00, 0); // 1 minute = 60,000 ms
        AtomicLong al = LocalTimeConversions.toAtomicLong(lt, converter);
        assertEquals(60_000L, al.get());
    }

    @Test
    public void testToStringBasic() {
        LocalTime lt = LocalTime.of(13, 45, 30, 250_000_000);
        String expected = lt.format(DateTimeFormatter.ISO_LOCAL_TIME);
        assertEquals(expected, LocalTimeConversions.toString(lt, converter));
    }

    @Test
    public void testToCalendarBasic() {
        LocalTime lt = LocalTime.of(09, 15, 30, 750_000_000);
        Calendar cal = LocalTimeConversions.toCalendar(lt, converter);
        assertEquals(lt.getHour(), cal.get(Calendar.HOUR_OF_DAY));
        assertEquals(lt.getMinute(), cal.get(Calendar.MINUTE));
        assertEquals(lt.getSecond(), cal.get(Calendar.SECOND));
        assertEquals(lt.getNano() / 1_000_000, cal.get(Calendar.MILLISECOND));
    }

    /* -----------------------------------------------------------------------
     *  Edge‑case and exception handling tests
     * ----------------------------------------------------------------------- */

    @Test
    public void testToIntegerWithMidnight() {
        LocalTime lt = LocalTime.MIDNIGHT; // 00:00
        assertEquals(0, LocalTimeConversions.toInteger(lt, converter));
    }

    @Test
    public void testToLongWithMaximum() {
        LocalTime lt = LocalTime.MAX; // 23:59:59.999999999
        long expected = lt.toNanoOfDay() / 1_000_000L;
        assertEquals(expected, LocalTimeConversions.toLong(lt, converter));
    }

    @Test
    public void testToDoublePrecision() {
        LocalTime lt = LocalTime.of(23, 59, 59, 999_999_999);
        double result = LocalTimeConversions.toDouble(lt, converter);
        // Expected seconds of day = 86_399.999999999
        assertEquals(86_399.999999999, result, 1e-12);
    }

    @Test
    public void testToBigDecimalRounding() {
        // A time that yields a repeating decimal when divided by 1_000_000_000
        LocalTime lt = LocalTime.of(00, 00, 00, 1); // 1 nanosecond
        BigDecimal result = LocalTimeConversions.toBigDecimal(lt, converter);
        // Scale is 9, so the value should be 0.000000001
        assertEquals(new BigDecimal("0.000000001"), result);
    }

    @Test
    public void testToAtomicIntegerMaxValue() {
        // The biggest millisecond value fits into int, verify no overflow
        LocalTime lt = LocalTime.MAX;
        AtomicInteger ai = LocalTimeConversions.toAtomicInteger(lt, converter);
        long expectedMs = lt.toNanoOfDay() / 1_000_000L;
        assertEquals((int) expectedMs, ai.get());
    }

    @Test
    public void testToCalendarTimeZoneEffect() {
        // Use a non‑default time‑zone to ensure the calendar respects the converter's option
        TimeZone tz = TimeZone.getTimeZone("UTC");
        when(options.getTimeZone()).thenReturn(tz);
        LocalTime lt = LocalTime.of(10, 20, 30, 400_000_000);
        Calendar cal = LocalTimeConversions.toCalendar(lt, converter);
        assertEquals(tz, cal.getTimeZone());
        assertEquals(lt.getHour(), cal.get(Calendar.HOUR_OF_DAY));
        assertEquals(lt.getMinute(), cal.get(Calendar.MINUTE));
        assertEquals(lt.getSecond(), cal.get(Calendar.SECOND));
        assertEquals(lt.getNano() / 1_000_000, cal.get(Calendar.MILLISECOND));
    }

    @Test(expected = NullPointerException.class)
    public void testToMapNullInput() {
        LocalTimeConversions.toMap(null, converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToIntegerNullInput() {
        LocalTimeConversions.toInteger(null, converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToLongNullInput() {
        LocalTimeConversions.toLong(null, converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToDoubleNullInput() {
        LocalTimeConversions.toDouble(null, converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToBigIntegerNullInput() {
        LocalTimeConversions.toBigInteger(null, converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToBigDecimalNullInput() {
        LocalTimeConversions.toBigDecimal(null, converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToAtomicIntegerNullInput() {
        LocalTimeConversions.toAtomicInteger(null, converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToAtomicLongNullInput() {
        LocalTimeConversions.toAtomicLong(null, converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToStringNullInput() {
        LocalTimeConversions.toString(null, converter);
    }

    @Test(expected = NullPointerException.class)
    public void testToCalendarNullInput() {
        LocalTimeConversions.toCalendar(null, converter);
    }
}
