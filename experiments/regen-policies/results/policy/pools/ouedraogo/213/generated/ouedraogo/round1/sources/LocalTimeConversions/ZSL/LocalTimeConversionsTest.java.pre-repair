package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;
import org.junit.Before;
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

    private Converter mockConverter;
    private ConverterOptions mockOptions;
    private TimeZone testTimeZone = TimeZone.getTimeZone("UTC");

    @Before
    public void setUp() {
        // Create a mock Converter that returns a mock ConverterOptions with a known TimeZone.
        mockConverter = Mockito.mock(Converter.class);
        mockOptions = Mockito.mock(ConverterOptions.class);
        Mockito.when(mockConverter.getOptions()).thenReturn(mockOptions);
        Mockito.when(mockOptions.getTimeZone()).thenReturn(testTimeZone);
    }

    @Test
    public void testToMap() {
        LocalTime lt = LocalTime.of(10, 15, 30, 123_456_789);
        Map<String, Object> result = LocalTimeConversions.toMap(lt, mockConverter);
        assertNotNull(result);
        // MapConversions.LOCAL_TIME is a public constant; we reference it via its class.
        assertTrue(result.containsKey(MapConversions.LOCAL_TIME));
        assertEquals(lt.toString(), result.get(MapConversions.LOCAL_TIME));
    }

    @Test
    public void testToIntegerAndToLong() {
        // 13:45:20.500 (13h 45m 20s 500ms)
        LocalTime lt = LocalTime.of(13, 45, 20, 500_000_000);
        int intResult = LocalTimeConversions.toInteger(lt, mockConverter);
        long longResult = LocalTimeConversions.toLong(lt, mockConverter);

        // Expected milliseconds since start of day
        long expectedMillis = lt.toNanoOfDay() / 1_000_000L;
        assertEquals((int) expectedMillis, intResult);
        assertEquals(expectedMillis, longResult);
    }

    @Test
    public void testToDouble() {
        // 00:00:01.250 (1.250 seconds)
        LocalTime lt = LocalTime.of(0, 0, 1, 250_000_000);
        double doubleResult = LocalTimeConversions.toDouble(lt, mockConverter);
        double expectedSeconds = lt.toNanoOfDay() / 1_000_000_000.0;
        assertEquals(expectedSeconds, doubleResult, 0.000_000_001);
    }

    @Test
    public void testToBigInteger() {
        LocalTime lt = LocalTime.of(23, 59, 59, 999_999_999);
        BigInteger bi = LocalTimeConversions.toBigInteger(lt, mockConverter);
        assertEquals(BigInteger.valueOf(lt.toNanoOfDay()), bi);
    }

    @Test
    public void testToBigDecimal() {
        // 12:00:00.123456789 => 43200.123456789 seconds
        LocalTime lt = LocalTime.of(12, 0, 0, 123_456_789);
        BigDecimal bd = LocalTimeConversions.toBigDecimal(lt, mockConverter);
        // Expected value: nanoseconds / 1_000_000_000 with scale 9 and HALF_UP rounding
        BigDecimal expected = new BigDecimal(lt.toNanoOfDay())
                .divide(new BigDecimal(1_000_000_000L), 9, java.math.RoundingMode.HALF_UP);
        assertEquals(0, expected.compareTo(bd));
        assertEquals(9, bd.scale());
    }

    @Test
    public void testToAtomicIntegerAndAtomicLong() {
        LocalTime lt = LocalTime.of(01, 02, 03, 004_005_006);
        AtomicInteger ai = LocalTimeConversions.toAtomicInteger(lt, mockConverter);
        AtomicLong al = LocalTimeConversions.toAtomicLong(lt, mockConverter);
        long expectedMillis = lt.toNanoOfDay() / 1_000_000L;
        assertEquals((int) expectedMillis, ai.get());
        assertEquals(expectedMillis, al.get());
    }

    @Test
    public void testToString() {
        LocalTime lt = LocalTime.of(5, 6, 7, 89_000_000);
        String str = LocalTimeConversions.toString(lt, mockConverter);
        // The ISO_LOCAL_TIME formatter does not trim trailing zeros beyond the second unless they are all zero.
        String expected = lt.format(DateTimeFormatter.ISO_LOCAL_TIME);
        assertEquals(expected, str);
    }

    @Test
    public void testToCalendarMidnight() {
        LocalTime lt = LocalTime.MIDNIGHT; // 00:00:00.000
        Calendar cal = LocalTimeConversions.toCalendar(lt, mockConverter);
        assertEquals(testTimeZone, cal.getTimeZone());
        assertEquals(0, cal.get(Calendar.HOUR_OF_DAY));
        assertEquals(0, cal.get(Calendar.MINUTE));
        assertEquals(0, cal.get(Calendar.SECOND));
        assertEquals(0, cal.get(Calendar.MILLISECOND));
    }

    @Test
    public void testToCalendarWithNanoseconds() {
        // 14:30:15.999_999_999 (almost 1 ms short of next millisecond)
        LocalTime lt = LocalTime.of(14, 30, 15, 999_999_999);
        Calendar cal = LocalTimeConversions.toCalendar(lt, mockConverter);
        assertEquals(testTimeZone, cal.getTimeZone());
        assertEquals(14, cal.get(Calendar.HOUR_OF_DAY));
        assertEquals(30, cal.get(Calendar.MINUTE));
        assertEquals(15, cal.get(Calendar.SECOND));
        // nanoseconds -> milliseconds truncates the fraction
        assertEquals(999, cal.get(Calendar.MILLISECOND));
    }

    @Test
    public void testRoundTripCalendarToLocalTimeConsistency() {
        // Verify that the Calendar fields set by toCalendar correspond to the original LocalTime
        LocalTime original = LocalTime.of(22, 59, 59, 123_456_789);
        Calendar cal = LocalTimeConversions.toCalendar(original, mockConverter);
        // Re‑create a LocalTime from the Calendar fields (ignoring date part)
        LocalTime recreated = LocalTime.of(
                cal.get(Calendar.HOUR_OF_DAY),
                cal.get(Calendar.MINUTE),
                cal.get(Calendar.SECOND),
                cal.get(Calendar.MILLISECOND) * 1_000_000); // back to nanoseconds
        // The recreated time loses sub‑millisecond precision, which is expected.
        assertEquals(original.truncatedTo(java.time.temporal.ChronoUnit.MILLIS), recreated);
    }
}
