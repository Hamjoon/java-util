package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactLinkedMap;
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

    /** Helper to create a mock Converter that returns a ConverterOptions with the supplied TimeZone. */
    private static Converter mockConverterWith(TimeZone tz) {
        ConverterOptions options = Mockito.mock(ConverterOptions.class);
        Mockito.when(options.getTimeZone()).thenReturn(tz);
        Converter converter = Mockito.mock(Converter.class);
        Mockito.when(converter.getOptions()).thenReturn(options);
        return converter;
    }

    /** -------------------  Basic functionality tests  ------------------- */

    @Test
    public void testToMapBasic() {
        LocalTime lt = LocalTime.of(12, 34, 56, 123_456_789);
        Converter conv = mockConverterWith(TimeZone.getTimeZone("UTC"));
        Map<String, Object> map = LocalTimeConversions.toMap(lt, conv);
        assertNotNull(map);
        assertEquals(1, map.size());
        // The value should be the ISO‑8601 representation of the LocalTime
        assertThat(map.values(), contains((Object) lt.toString()));
    }

    @Test
    public void testToIntegerBasic() {
        LocalTime lt = LocalTime.of(1, 2, 3, 4_000_000); // 4 ms
        Converter conv = mockConverterWith(TimeZone.getTimeZone("UTC"));
        int result = LocalTimeConversions.toInteger(lt, conv);
        // toInteger returns milliseconds of the day truncated to int
        long expected = lt.toNanoOfDay() / 1_000_000L;
        assertEquals((int) expected, result);
    }

    @Test
    public void testToLongBasic() {
        LocalTime lt = LocalTime.of(23, 59, 59, 999_999_999);
        Converter conv = mockConverterWith(TimeZone.getTimeZone("UTC"));
        long result = LocalTimeConversions.toLong(lt, conv);
        long expected = lt.toNanoOfDay() / 1_000_000L;
        assertEquals(expected, result);
    }

    @Test
    public void testToDoubleBasic() {
        LocalTime lt = LocalTime.of(6, 30, 15, 500_000_000); // half a second
        Converter conv = mockConverterWith(TimeZone.getTimeZone("UTC"));
        double result = LocalTimeConversions.toDouble(lt, conv);
        double expected = lt.toNanoOfDay() / 1_000_000_000.0;
        assertEquals(expected, result, 0.0);
    }

    @Test
    public void testToBigIntegerBasic() {
        LocalTime lt = LocalTime.of(12, 0, 0, 0);
        Converter conv = mockConverterWith(TimeZone.getTimeZone("UTC"));
        BigInteger bi = LocalTimeConversions.toBigInteger(lt, conv);
        assertEquals(BigInteger.valueOf(lt.toNanoOfDay()), bi);
    }

    @Test
    public void testToBigDecimalBasic() {
        LocalTime lt = LocalTime.of(12, 0, 0, 123_456_789);
        Converter conv = mockConverterWith(TimeZone.getTimeZone("UTC"));
        BigDecimal bd = LocalTimeConversions.toBigDecimal(lt, conv);
        // Expected value = nanoseconds / 1_000_000_000 with scale 9 (rounded HALF_UP)
        BigDecimal expected = new BigDecimal(lt.toNanoOfDay())
                .divide(new BigDecimal(1_000_000_000), 9, java.math.RoundingMode.HALF_UP);
        assertEquals(expected, bd);
        assertEquals(9, bd.scale());
    }

    @Test
    public void testToAtomicIntegerBasic() {
        LocalTime lt = LocalTime.of(2, 0, 0, 0);
        Converter conv = mockConverterWith(TimeZone.getTimeZone("UTC"));
        AtomicInteger ai = LocalTimeConversions.toAtomicInteger(lt, conv);
        long expectedMillis = lt.toNanoOfDay() / 1_000_000L;
        assertEquals((int) expectedMillis, ai.get());
    }

    @Test
    public void testToAtomicLongBasic() {
        LocalTime lt = LocalTime.of(2, 0, 0, 0);
        Converter conv = mockConverterWith(TimeZone.getTimeZone("UTC"));
        AtomicLong al = LocalTimeConversions.toAtomicLong(lt, conv);
        long expectedMillis = lt.toNanoOfDay() / 1_000_000L;
        assertEquals(expectedMillis, al.get());
    }

    @Test
    public void testToStringBasic() {
        LocalTime lt = LocalTime.of(9, 8, 7, 654_321_000);
        Converter conv = mockConverterWith(TimeZone.getTimeZone("UTC"));
        String s = LocalTimeConversions.toString(lt, conv);
        assertEquals(lt.format(DateTimeFormatter.ISO_LOCAL_TIME), s);
    }

    @Test
    public void testToCalendarBasic() {
        LocalTime lt = LocalTime.of(15, 45, 30, 250_000_000); // 250 ms
        Converter conv = mockConverterWith(TimeZone.getTimeZone("America/New_York"));
        Calendar cal = LocalTimeConversions.toCalendar(lt, conv);
        assertEquals(15, cal.get(Calendar.HOUR_OF_DAY));
        assertEquals(45, cal.get(Calendar.MINUTE));
        assertEquals(30, cal.get(Calendar.SECOND));
        assertEquals(250, cal.get(Calendar.MILLISECOND));
        // Ensure the calendar’s time zone matches the one supplied by the converter
        assertEquals(TimeZone.getTimeZone("America/New_York"), cal.getTimeZone());
    }

    /** -------------------  Edge‑case and exception tests  ------------------- */

    @Test(expected = NullPointerException.class)
    public void testToMapNullInput() {
        Converter conv = mockConverterWith(TimeZone.getTimeZone("UTC"));
        LocalTimeConversions.toMap(null, conv);
    }

    @Test(expected = NullPointerException.class)
    public void testToIntegerNullInput() {
        Converter conv = mockConverterWith(TimeZone.getTimeZone("UTC"));
        LocalTimeConversions.toInteger(null, conv);
    }

    @Test
    public void testToIntegerMidnight() {
        LocalTime midnight = LocalTime.MIDNIGHT;
        Converter conv = mockConverterWith(TimeZone.getTimeZone("UTC"));
        int result = LocalTimeConversions.toInteger(midnight, conv);
        assertEquals(0, result);
    }

    @Test
    public void testToLongMaxTime() {
        LocalTime max = LocalTime.of(23, 59, 59, 999_999_999);
        Converter conv = mockConverterWith(TimeZone.getTimeZone("UTC"));
        long result = LocalTimeConversions.toLong(max, conv);
        long expected = max.toNanoOfDay() / 1_000_000L;
        assertEquals(expected, result);
        // Verify that the result fits into a signed 64‑bit long (it should)
        assertTrue(result > 0);
    }

    @Test
    public void testToDoublePrecision() {
        LocalTime lt = LocalTime.of(0, 0, 0, 1); // 1 nanosecond
        Converter conv = mockConverterWith(TimeZone.getTimeZone("UTC"));
        double d = LocalTimeConversions.toDouble(lt, conv);
        // 1 ns = 1e‑9 seconds
        assertEquals(1e-9, d, 1e-12);
    }

    @Test
    public void testToBigDecimalRoundingUp() {
        // 0.1234567895 seconds -> should round up to 0.123456790
        long nanos = 123_456_789_500L; // 0.1234567895 seconds
        LocalTime lt = LocalTime.ofSecondOfDay(0).plusNanos(nanos);
        Converter conv = mockConverterWith(TimeZone.getTimeZone("UTC"));
        BigDecimal bd = LocalTimeConversions.toBigDecimal(lt, conv);
        assertEquals(new BigDecimal("0.123456790"), bd);
    }

    @Test
    public void testToAtomicIntegerOverflow() {
        // Create a time that exceeds Integer.MAX_VALUE milliseconds (≈ 24 days) – not possible within a day,
        // but we verify that the conversion simply truncates to int as per implementation.
        LocalTime lt = LocalTime.of(23, 59, 59, 999_999_999);
        Converter conv = mockConverterWith(TimeZone.getTimeZone("UTC"));
        AtomicInteger ai = LocalTimeConversions.toAtomicInteger(lt, conv);
        long expectedMillis = lt.toNanoOfDay() / 1_000_000L;
        assertEquals((int) expectedMillis, ai.get());
    }

    @Test(expected = NullPointerException.class)
    public void testToCalendarNullInput() {
        Converter conv = mockConverterWith(TimeZone.getTimeZone("UTC"));
        LocalTimeConversions.toCalendar(null, conv);
    }

    @Test
    public void testToCalendarWithDifferentTimeZone() {
        LocalTime lt = LocalTime.of(10, 20, 30, 500_000_000);
        Converter conv = mockConverterWith(TimeZone.getTimeZone("Asia/Tokyo"));
        Calendar cal = LocalTimeConversions.toCalendar(lt, conv);
        assertEquals(TimeZone.getTimeZone("Asia/Tokyo"), cal.getTimeZone());
        // The fields should still reflect the LocalTime irrespective of the zone.
        assertEquals(10, cal.get(Calendar.HOUR_OF_DAY));
        assertEquals(20, cal.get(Calendar.MINUTE));
        assertEquals(30, cal.get(Calendar.SECOND));
        assertEquals(500, cal.get(Calendar.MILLISECOND));
    }

    /** Utility test to ensure that toString returns exactly the ISO format without extra fraction digits. */
    @Test
    public void testToStringExactFormat() {
        LocalTime lt = LocalTime.of(13, 5, 9, 0);
        Converter conv = mockConverterWith(TimeZone.getTimeZone("UTC"));
        String s = LocalTimeConversions.toString(lt, conv);
        // Expected format is HH:mm:ss (no fraction because nanos are zero)
        assertEquals("13:05:09", s);
    }
}
