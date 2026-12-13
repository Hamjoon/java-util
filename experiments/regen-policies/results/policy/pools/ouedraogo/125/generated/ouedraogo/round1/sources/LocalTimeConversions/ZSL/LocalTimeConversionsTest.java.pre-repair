package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.CompactMap;
import com.cedarsoftware.util.convert.LocalTimeConversions;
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

public class LocalTimeConversionsTest {

    /** Helper creates a Converter with default options (default time‑zone). */
    private Converter createDefaultConverter() {
        // The concrete implementation of ConverterOptions is not shown,
        // but it is part of the public API and has a public no‑arg constructor.
        // Using the default instance is sufficient for the tests that do not
        // depend on custom options.
        return new Converter(new ConverterOptions());
    }

    @Test
    public void testToMap() {
        LocalTime lt = LocalTime.of(12, 34, 56, 123_456_789);
        Converter conv = createDefaultConverter();

        Map<String, Object> map = LocalTimeConversions.toMap(lt, conv);

        // The map must contain exactly one entry whose key is the constant defined in MapConversions.TIME
        // (the constant is a public static final String).  We reference it directly.
        assertEquals(1, map.size());
        assertTrue(map.containsKey(MapConversions.TIME));
        assertEquals(lt.toString(), map.get(MapConversions.TIME));
    }

    @Test
    public void testToInteger() {
        // 01:02:03.004005006  -> nanoseconds = 1h*3_600_000_000_000 + 2m*60_000_000_000 + 3s*1_000_000_000 + 4_005_006 ns
        LocalTime lt = LocalTime.of(1, 2, 3, 4_005_006);
        Converter conv = createDefaultConverter();

        int result = LocalTimeConversions.toInteger(lt, conv);
        long expectedMillis = lt.toNanoOfDay() / 1_000_000L;
        assertEquals((int) expectedMillis, result);
    }

    @Test
    public void testToLong() {
        LocalTime lt = LocalTime.of(23, 59, 59, 999_999_999);
        Converter conv = createDefaultConverter();

        long result = LocalTimeConversions.toLong(lt, conv);
        long expected = lt.toNanoOfDay() / 1_000_000L;
        assertEquals(expected, result);
    }

    @Test
    public void testToDouble() {
        LocalTime lt = LocalTime.of(6, 30, 15, 250_000_000); // 6:30:15.250
        Converter conv = createDefaultConverter();

        double result = LocalTimeConversions.toDouble(lt, conv);
        double expected = lt.toNanoOfDay() / 1_000_000_000.0;
        assertEquals(expected, result, 0.0);
    }

    @Test
    public void testToBigInteger() {
        LocalTime lt = LocalTime.of(0, 0, 0, 1); // 1 nanosecond after midnight
        Converter conv = createDefaultConverter();

        BigInteger result = LocalTimeConversions.toBigInteger(lt, conv);
        BigInteger expected = BigInteger.valueOf(lt.toNanoOfDay());
        assertEquals(expected, result);
    }

    @Test
    public void testToBigDecimal() {
        LocalTime lt = LocalTime.of(12, 0, 0, 500_000_000); // noon + 0.5 sec
        Converter conv = createDefaultConverter();

        BigDecimal result = LocalTimeConversions.toBigDecimal(lt, conv);
        BigDecimal expected = new BigDecimal(lt.toNanoOfDay())
                .divide(BigDecimal.valueOf(1_000_000_000L), 9, RoundingMode.HALF_UP);
        assertEquals(0, expected.compareTo(result));
    }

    @Test
    public void testToAtomicInteger() {
        LocalTime lt = LocalTime.of(2, 0, 0, 0); // 2 hours = 7_200_000 ms
        Converter conv = createDefaultConverter();

        AtomicInteger atomicInt = LocalTimeConversions.toAtomicInteger(lt, conv);
        long expectedMillis = lt.toNanoOfDay() / 1_000_000L;
        assertEquals((int) expectedMillis, atomicInt.get());
    }

    @Test
    public void testToAtomicLong() {
        LocalTime lt = LocalTime.of(0, 30, 0, 0); // 30 minutes = 1_800_000 ms
        Converter conv = createDefaultConverter();

        AtomicLong atomicLong = LocalTimeConversions.toAtomicLong(lt, conv);
        long expectedMillis = lt.toNanoOfDay() / 1_000_000L;
        assertEquals(expectedMillis, atomicLong.get());
    }

    @Test
    public void testToString() {
        LocalTime lt = LocalTime.of(9, 8, 7, 654_321_000);
        Converter conv = createDefaultConverter();

        String result = LocalTimeConversions.toString(lt, conv);
        String expected = lt.format(DateTimeFormatter.ISO_LOCAL_TIME);
        assertEquals(expected, result);
    }

    @Test
    public void testToCalendar() {
        // Choose a time that includes hour, minute, second and nanosecond part.
        LocalTime lt = LocalTime.of(15, 45, 30, 123_456_789);
        Converter conv = createDefaultConverter();

        Calendar cal = LocalTimeConversions.toCalendar(lt, conv);

        // Verify the calendar fields match the LocalTime values.
        assertEquals(lt.getHour(), cal.get(Calendar.HOUR_OF_DAY));
        assertEquals(lt.getMinute(), cal.get(Calendar.MINUTE));
        assertEquals(lt.getSecond(), cal.get(Calendar.SECOND));
        assertEquals(lt.getNano() / 1_000_000, cal.get(Calendar.MILLISECOND));

        // Verify the timezone of the Calendar is the same as the Converter's timezone.
        TimeZone expectedTZ = conv.getOptions().getTimeZone();
        assertEquals(expectedTZ, cal.getTimeZone());
    }

    @Test
    public void testAllConversionsConsistent() {
        // This test runs through a collection of representative LocalTime values
        // and checks that each conversion method is internally consistent.
        LocalTime[] samples = new LocalTime[] {
                LocalTime.MIDNIGHT,
                LocalTime.NOON,
                LocalTime.of(1, 1, 1, 1),
                LocalTime.of(23, 59, 59, 999_999_999),
                LocalTime.of(12, 34, 56, 789_000_000)
        };
        Converter conv = createDefaultConverter();

        for (LocalTime lt : samples) {
            long nano = lt.toNanoOfDay();

            assertEquals((int) (nano / 1_000_000L), LocalTimeConversions.toInteger(lt, conv));
            assertEquals(nano / 1_000_000L, LocalTimeConversions.toLong(lt, conv));
            assertEquals(nano / 1_000_000_000.0, LocalTimeConversions.toDouble(lt, conv), 0.0);
            assertEquals(BigInteger.valueOf(nano), LocalTimeConversions.toBigInteger(lt, conv));
            assertEquals(0,
                    new BigDecimal(nano).divide(BigDecimal.valueOf(1_000_000_000L), 9, RoundingMode.HALF_UP)
                            .compareTo(LocalTimeConversions.toBigDecimal(lt, conv)));
            assertEquals((int) (nano / 1_000_000L), LocalTimeConversions.toAtomicInteger(lt, conv).get());
            assertEquals(nano / 1_000_000L, LocalTimeConversions.toAtomicLong(lt, conv).get());
            assertEquals(lt.format(DateTimeFormatter.ISO_LOCAL_TIME), LocalTimeConversions.toString(lt, conv));

            Map<String, Object> map = LocalTimeConversions.toMap(lt, conv);
            assertEquals(lt.toString(), map.get(MapConversions.TIME));

            Calendar cal = LocalTimeConversions.toCalendar(lt, conv);
            assertEquals(lt.getHour(), cal.get(Calendar.HOUR_OF_DAY));
            assertEquals(lt.getMinute(), cal.get(Calendar.MINUTE));
            assertEquals(lt.getSecond(), cal.get(Calendar.SECOND));
            assertEquals(lt.getNano() / 1_000_000, cal.get(Calendar.MILLISECOND));
        }
    }
}
