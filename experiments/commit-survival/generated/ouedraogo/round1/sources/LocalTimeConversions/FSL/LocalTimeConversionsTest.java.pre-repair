package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalTimeConversions;
import com.cedarsoftware.util.CompactLinkedMap;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.math.RoundingMode;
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

    /** Helper to create a mock {@link Converter} that returns a known {@link TimeZone}. */
    private static Converter mockConverterWithUTC() {
        Converter converter = mock(Converter.class);
        ConverterOptions options = mock(ConverterOptions.class);
        when(converter.getOptions()).thenReturn(options);
        when(options.getTimeZone()).thenReturn(TimeZone.getTimeZone("UTC"));
        return converter;
    }

    @Test
    public void testToMapContainsOnlyTimeString() {
        Converter converter = mockConverterWithUTC();
        LocalTime time = LocalTime.of(12, 34, 56, 123_000_000); // 12:34:56.123
        Map<String, Object> map = LocalTimeConversions.toMap(time, converter);

        assertThat("Map should contain exactly one entry", map.entrySet(), hasSize(1));
        // The value must be the ISO‑8601 representation of the LocalTime
        assertEquals("Map value must be LocalTime.toString()", time.toString(), map.values().iterator().next());
    }

    @Test
    public void testToIntegerAndLongConversions() {
        Converter converter = mockConverterWithUTC();
        LocalTime time = LocalTime.of(1, 2, 3, 456_789_000); // 1:02:03.456789
        long nanos = time.toNanoOfDay();

        int expectedInt = (int) (nanos / 1_000_000L); // milliseconds as int
        long expectedLong = nanos / 1_000_000L;      // milliseconds as long

        assertEquals(expectedInt, LocalTimeConversions.toInteger(time, converter));
        assertEquals(expectedLong, LocalTimeConversions.toLong(time, converter));
    }

    @Test
    public void testToDoubleConversion() {
        Converter converter = mockConverterWithUTC();
        LocalTime time = LocalTime.of(0, 0, 0, 500_000_000); // exactly half a second
        double expected = time.toNanoOfDay() / 1_000_000_000.0;
        assertEquals(expected, LocalTimeConversions.toDouble(time, converter), 0.0);
    }

    @Test
    public void testToBigIntegerConversion() {
        Converter converter = mockConverterWithUTC();
        LocalTime time = LocalTime.MAX; // 23:59:59.999999999
        BigInteger expected = BigInteger.valueOf(time.toNanoOfDay());
        assertEquals(expected, LocalTimeConversions.toBigInteger(time, converter));
    }

    @Test
    public void testToBigDecimalConversionAndRounding() {
        Converter converter = mockConverterWithUTC();

        // A time with a nanosecond value that does not divide evenly by 1_000_000_000
        LocalTime time = LocalTime.of(0, 0, 0, 1); // 1 nanosecond
        BigDecimal expected = new BigDecimal(time.toNanoOfDay())
                .divide(LocalTimeConversions.BILLION, 9, RoundingMode.HALF_UP);
        assertEquals(expected, LocalTimeConversions.toBigDecimal(time, converter));

        // Verify scale is exactly 9
        assertEquals(9, LocalTimeConversions.toBigDecimal(time, converter).scale());

        // Another example: half a second
        LocalTime halfSecond = LocalTime.of(0, 0, 0, 500_000_000);
        BigDecimal expectedHalf = new BigDecimal(halfSecond.toNanoOfDay())
                .divide(LocalTimeConversions.BILLION, 9, RoundingMode.HALF_UP);
        assertEquals(expectedHalf, LocalTimeConversions.toBigDecimal(halfSecond, converter));
    }

    @Test
    public void testAtomicIntegerAndAtomicLongConversions() {
        Converter converter = mockConverterWithUTC();
        LocalTime time = LocalTime.of(2, 30, 15, 250_000_000); // 2:30:15.250
        long nanos = time.toNanoOfDay();
        long millis = nanos / 1_000_000L;

        AtomicInteger atomicInt = LocalTimeConversions.toAtomicInteger(time, converter);
        AtomicLong atomicLong = LocalTimeConversions.toAtomicLong(time, converter);

        assertEquals((int) millis, atomicInt.get());
        assertEquals(millis, atomicLong.get());
    }

    @Test
    public void testToStringUsesISO_LOCAL_TIMEFormatter() {
        Converter converter = mockConverterWithUTC();
        LocalTime time = LocalTime.of(23, 59, 59, 999_999_999);
        String expected = time.format(DateTimeFormatter.ISO_LOCAL_TIME);
        assertEquals(expected, LocalTimeConversions.toString(time, converter));
    }

    @Test
    public void testToCalendarCopiesAllFieldsAndUsesProvidedTimeZone() {
        Converter converter = mockConverterWithUTC();
        LocalTime time = LocalTime.of(13, 45, 30, 123_456_789); // 13:45:30.123456789
        Calendar cal = LocalTimeConversions.toCalendar(time, converter);

        // Verify timezone is UTC as supplied by the mock
        assertEquals(TimeZone.getTimeZone("UTC"), cal.getTimeZone());

        // Verify individual fields
        assertEquals(time.getHour(), cal.get(Calendar.HOUR_OF_DAY));
        assertEquals(time.getMinute(), cal.get(Calendar.MINUTE));
        assertEquals(time.getSecond(), cal.get(Calendar.SECOND));
        // Milliseconds are derived from nanoseconds / 1_000_000
        int expectedMillis = time.getNano() / 1_000_000;
        assertEquals(expectedMillis, cal.get(Calendar.MILLISECOND));
    }

    @Test
    public void testEdgeCasesMidnightAndMaximumTime() {
        Converter converter = mockConverterWithUTC();

        // Midnight (00:00)
        LocalTime midnight = LocalTime.MIDNIGHT;
        assertEquals(0, LocalTimeConversions.toInteger(midnight, converter));
        assertEquals(0L, LocalTimeConversions.toLong(midnight, converter));
        assertEquals(0.0, LocalTimeConversions.toDouble(midnight, converter), 0.0);
        assertEquals(BigInteger.ZERO, LocalTimeConversions.toBigInteger(midnight, converter));
        assertEquals(BigDecimal.ZERO.setScale(9), LocalTimeConversions.toBigDecimal(midnight, converter));

        // Maximum time (23:59:59.999999999)
        LocalTime max = LocalTime.MAX;
        long maxNanos = max.toNanoOfDay();
        int maxInt = (int) (maxNanos / 1_000_000L);
        long maxLong = maxNanos / 1_000_000L;
        double maxDouble = maxNanos / 1_000_000_000.0;

        assertEquals(maxInt, LocalTimeConversions.toInteger(max, converter));
        assertEquals(maxLong, LocalTimeConversions.toLong(max, converter));
        assertEquals(maxDouble, LocalTimeConversions.toDouble(max, converter), 0.0);
        assertEquals(BigInteger.valueOf(maxNanos), LocalTimeConversions.toBigInteger(max, converter));

        BigDecimal expectedMaxBD = new BigDecimal(maxNanos)
                .divide(LocalTimeConversions.BILLION, 9, RoundingMode.HALF_UP);
        assertEquals(expectedMaxBD, LocalTimeConversions.toBigDecimal(max, converter));
    }
}
