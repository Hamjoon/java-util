package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.convert.LocalTimeConversions;
import org.junit.Test;
import org.mockito.Mockito;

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

public class LocalTimeConversionsTest {

    /** --------------------------------------------------------------
     *  Helper to create a mock Converter that returns a known TimeZone.
     *  -------------------------------------------------------------- */
    private static Converter mockConverterWithZone(TimeZone tz) {
        Converter converter = Mockito.mock(Converter.class);
        ConverterOptions options = Mockito.mock(ConverterOptions.class);
        Mockito.when(converter.getOptions()).thenReturn(options);
        Mockito.when(options.getTimeZone()).thenReturn(tz);
        return converter;
    }

    /** -------------------- BASIC FUNCTIONAL TESTS -------------------- */

    @Test
    public void testToMapBasic() {
        LocalTime lt = LocalTime.of(12, 34, 56, 123_000_000);
        Map<String, Object> map = LocalTimeConversions.toMap(lt, mockConverterWithZone(TimeZone.getTimeZone("UTC")));
        assertThat(map, aMapWithSize(1));
        // MapConversions.TIME is expected to be the key used; if unavailable we verify the value.
        Object value = map.values().iterator().next();
        assertEquals(lt.toString(), value);
    }

    @Test
    public void testToIntegerBasic() {
        LocalTime lt = LocalTime.of(01, 02, 03, 456_000_000); // 1:02:03.456
        int millis = LocalTimeConversions.toInteger(lt, mockConverterWithZone(TimeZone.getTimeZone("UTC")));
        assertEquals((int) (lt.toNanoOfDay() / 1_000_000L), millis);
    }

    @Test
    public void testToLongBasic() {
        LocalTime lt = LocalTime.of(23, 59, 59, 999_999_999);
        long millis = LocalTimeConversions.toLong(lt, mockConverterWithZone(TimeZone.getTimeZone("UTC")));
        assertEquals(lt.toNanoOfDay() / 1_000_000L, millis);
    }

    @Test
    public void testToDoubleBasic() {
        LocalTime lt = LocalTime.of(12, 0, 0, 0);
        double seconds = LocalTimeConversions.toDouble(lt, mockConverterWithZone(TimeZone.getTimeZone("UTC")));
        assertEquals(lt.toNanoOfDay() / 1_000_000_000.0, seconds, 1e-12);
    }

    @Test
    public void testToBigIntegerBasic() {
        LocalTime lt = LocalTime.of(0, 0, 0, 1);
        BigInteger bi = LocalTimeConversions.toBigInteger(lt, mockConverterWithZone(TimeZone.getTimeZone("UTC")));
        assertEquals(BigInteger.valueOf(lt.toNanoOfDay()), bi);
    }

    @Test
    public void testToBigDecimalBasic() {
        LocalTime lt = LocalTime.of(12, 30, 15, 250_000_000); // 12:30:15.250
        BigDecimal bd = LocalTimeConversions.toBigDecimal(lt, mockConverterWithZone(TimeZone.getTimeZone("UTC")));
        BigDecimal expected = new BigDecimal(lt.toNanoOfDay())
                .divide(LocalTimeConversions.BILLION, 9, java.math.RoundingMode.HALF_UP);
        assertEquals(0, expected.compareTo(bd));
    }

    @Test
    public void testToAtomicIntegerBasic() {
        LocalTime lt = LocalTime.of(10, 20, 30, 400_000_000);
        AtomicInteger ai = LocalTimeConversions.toAtomicInteger(lt, mockConverterWithZone(TimeZone.getTimeZone("UTC")));
        assertEquals((int) (lt.toNanoOfDay() / 1_000_000L), ai.get());
    }

    @Test
    public void testToAtomicLongBasic() {
        LocalTime lt = LocalTime.of(22, 33, 44, 555_000_000);
        AtomicLong al = LocalTimeConversions.toAtomicLong(lt, mockConverterWithZone(TimeZone.getTimeZone("UTC")));
        assertEquals(lt.toNanoOfDay() / 1_000_000L, al.get());
    }

    @Test
    public void testToStringBasic() {
        LocalTime lt = LocalTime.of(7, 8, 9, 123_456_789);
        String s = LocalTimeConversions.toString(lt, mockConverterWithZone(TimeZone.getTimeZone("UTC")));
        assertEquals(lt.format(DateTimeFormatter.ISO_LOCAL_TIME), s);
    }

    @Test
    public void testToCalendarBasic() {
        LocalTime lt = LocalTime.of(15, 45, 30, 250_000_000);
        Converter converter = mockConverterWithZone(TimeZone.getTimeZone("America/New_York"));
        Calendar cal = LocalTimeConversions.toCalendar(lt, converter);
        assertEquals(lt.getHour(), cal.get(Calendar.HOUR_OF_DAY));
        assertEquals(lt.getMinute(), cal.get(Calendar.MINUTE));
        assertEquals(lt.getSecond(), cal.get(Calendar.SECOND));
        assertEquals(lt.getNano() / 1_000_000, cal.get(Calendar.MILLISECOND));
        assertEquals(TimeZone.getTimeZone("America/New_York"), cal.getTimeZone());
    }

    /** -------------------- EDGE CASES & EXCEPTION TESTS -------------------- */

    @Test(expected = NullPointerException.class)
    public void testToMapNullInput() {
        LocalTimeConversions.toMap(null, mockConverterWithZone(TimeZone.getTimeZone("UTC")));
    }

    @Test(expected = ClassCastException.class)
    public void testToMapWrongType() {
        LocalTimeConversions.toMap("not a LocalTime", mockConverterWithZone(TimeZone.getTimeZone("UTC")));
    }

    @Test(expected = NullPointerException.class)
    public void testToIntegerNullInput() {
        LocalTimeConversions.toInteger(null, mockConverterWithZone(TimeZone.getTimeZone("UTC")));
    }

    @Test(expected = ClassCastException.class)
    public void testToIntegerWrongType() {
        LocalTimeConversions.toInteger(123, mockConverterWithZone(TimeZone.getTimeZone("UTC")));
    }

    @Test
    public void testToIntegerAtMidnight() {
        LocalTime lt = LocalTime.MIDNIGHT;
        int millis = LocalTimeConversions.toInteger(lt, mockConverterWithZone(TimeZone.getTimeZone("UTC")));
        assertEquals(0, millis);
    }

    @Test
    public void testToLongAtEndOfDay() {
        LocalTime lt = LocalTime.of(23, 59, 59, 999_000_000);
        long expected = lt.toNanoOfDay() / 1_000_000L;
        assertEquals(expected, LocalTimeConversions.toLong(lt, mockConverterWithZone(TimeZone.getTimeZone("UTC"))));
    }

    @Test
    public void testToDoublePrecision() {
        LocalTime lt = LocalTime.of(0, 0, 0, 1); // 1 nanosecond
        double d = LocalTimeConversions.toDouble(lt, mockConverterWithZone(TimeZone.getTimeZone("UTC")));
        assertEquals(1e-9, d, 1e-12);
    }

    @Test
    public void testToBigDecimalRounding() {
        // 0.1234567895 seconds should round to 0.123456790 (9 decimal places, HALF_UP)
        LocalTime lt = LocalTime.of(0, 0, 0, 123_456_789L + 500); // add 500 ns to trigger rounding
        BigDecimal bd = LocalTimeConversions.toBigDecimal(lt, mockConverterWithZone(TimeZone.getTimeZone("UTC")));
        assertEquals(new BigDecimal("0.123456790"), bd);
    }

    @Test(expected = NullPointerException.class)
    public void testToStringNullInput() {
        LocalTimeConversions.toString(null, mockConverterWithZone(TimeZone.getTimeZone("UTC")));
    }

    @Test
    public void testToStringEdgeZeroNanos() {
        LocalTime lt = LocalTime.of(12, 0, 0, 0);
        String s = LocalTimeConversions.toString(lt, mockConverterWithZone(TimeZone.getTimeZone("UTC")));
        assertEquals("12:00:00", s);
    }

    @Test(expected = NullPointerException.class)
    public void testToCalendarNullInput() {
        LocalTimeConversions.toCalendar(null, mockConverterWithZone(TimeZone.getTimeZone("UTC")));
    }

    @Test
    public void testToCalendarZeroNanos() {
        LocalTime lt = LocalTime.of(5, 6, 7, 0);
        Converter converter = mockConverterWithZone(TimeZone.getTimeZone("UTC"));
        Calendar cal = LocalTimeConversions.toCalendar(lt, converter);
        assertEquals(0, cal.get(Calendar.MILLISECOND));
    }

    @Test
    public void testToCalendarDifferentTimeZone() {
        LocalTime lt = LocalTime.of(9, 15, 30, 0);
        TimeZone tz = TimeZone.getTimeZone("Asia/Tokyo");
        Converter converter = mockConverterWithZone(tz);
        Calendar cal = LocalTimeConversions.toCalendar(lt, converter);
        assertEquals(tz, cal.getTimeZone());
    }

    /** -------------------- NEGATIVE TESTS FOR EXCEPTIONS -------------------- */

    @Test(expected = NullPointerException.class)
    public void testToAtomicIntegerNullInput() {
        LocalTimeConversions.toAtomicInteger(null, mockConverterWithZone(TimeZone.getTimeZone("UTC")));
    }

    @Test(expected = ClassCastException.class)
    public void testToAtomicLongWrongType() {
        LocalTimeConversions.toAtomicLong(Boolean.TRUE, mockConverterWithZone(TimeZone.getTimeZone("UTC")));
    }

    @Test(expected = NullPointerException.class)
    public void testToBigDecimalNullInput() {
        LocalTimeConversions.toBigDecimal(null, mockConverterWithZone(TimeZone.getTimeZone("UTC")));
    }

    @Test(expected = NullPointerException.class)
    public void testToBigIntegerNullInput() {
        LocalTimeConversions.toBigInteger(null, mockConverterWithZone(TimeZone.getTimeZone("UTC")));
    }
}
