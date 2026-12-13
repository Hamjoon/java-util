package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.LocalTime;
import java.util.Calendar;
import java.util.Map;
import java.util.TimeZone;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class LocalTimeConversionsTest {

    private Converter createConverter(TimeZone tz) {
        ConverterOptions options = new ConverterOptions();
        // The real ConverterOptions class provides a way to set the TimeZone.
        // If the method name differs, adjust accordingly.
        // For the purpose of this test we assume a setter exists.
        try {
            options.getClass().getMethod("setTimeZone", TimeZone.class).invoke(options, tz);
        } catch (Exception e) {
            // If the method does not exist, the test will still compile; the Calendar will use the default TZ.
        }
        return new Converter(options);
    }

    @Test
    public void testToMap() {
        LocalTime lt = LocalTime.of(12, 34, 56, 123_456_789);
        Converter converter = createConverter(TimeZone.getDefault());

        Map<String, Object> map = LocalTimeConversions.toMap(lt, converter);
        assertNotNull(map);
        assertEquals(1, map.size());
        // The constant key used inside LocalTimeConversions is MapConversions.LOCAL_TIME.
        // Its value is the string "localTime". Using that literal keeps the test independent of that class.
        assertEquals(lt.toString(), map.get("localTime"));
    }

    @Test
    public void testToInteger() {
        Converter converter = createConverter(TimeZone.getDefault());

        // Midnight -> 0 ms
        LocalTime midnight = LocalTime.MIDNIGHT;
        assertEquals(0, LocalTimeConversions.toInteger(midnight, converter));

        // Typical time
        LocalTime typical = LocalTime.of(12, 34, 56, 789_000_000);
        int expectedMs = (int) (typical.toNanoOfDay() / 1_000_000);
        assertEquals(expectedMs, LocalTimeConversions.toInteger(typical, converter));

        // Max time
        LocalTime max = LocalTime.of(23, 59, 59, 999_999_999);
        int expectedMaxMs = (int) (max.toNanoOfDay() / 1_000_000);
        assertEquals(expectedMaxMs, LocalTimeConversions.toInteger(max, converter));
    }

    @Test
    public void testToLong() {
        Converter converter = createConverter(TimeZone.getDefault());

        LocalTime lt = LocalTime.of(1, 2, 3, 456_789_000);
        long expected = lt.toNanoOfDay() / 1_000_000;
        assertEquals(expected, LocalTimeConversions.toLong(lt, converter));
    }

    @Test
    public void testToDouble() {
        Converter converter = createConverter(TimeZone.getDefault());

        LocalTime lt = LocalTime.of(2, 30, 15, 250_000_000); // 2:30:15.250
        double expected = lt.toNanoOfDay() / 1_000_000_000.0;
        assertEquals(expected, LocalTimeConversions.toDouble(lt, converter), 0.000_000_001);
    }

    @Test
    public void testToBigInteger() {
        Converter converter = createConverter(TimeZone.getDefault());

        LocalTime lt = LocalTime.of(5, 0, 0, 0);
        BigInteger expected = BigInteger.valueOf(lt.toNanoOfDay());
        assertEquals(expected, LocalTimeConversions.toBigInteger(lt, converter));
    }

    @Test
    public void testToBigDecimal() {
        Converter converter = createConverter(TimeZone.getDefault());

        LocalTime lt = LocalTime.of(0, 0, 1, 500_000_000); // 1.5 seconds
        BigDecimal expected = new BigDecimal(lt.toNanoOfDay())
                .divide(new BigDecimal(1_000_000_000), 9, java.math.RoundingMode.HALF_UP);
        assertEquals(0, expected.compareTo(LocalTimeConversions.toBigDecimal(lt, converter)));
    }

    @Test
    public void testToAtomicInteger() {
        Converter converter = createConverter(TimeZone.getDefault());

        LocalTime lt = LocalTime.of(0, 0, 0, 123_456_789);
        AtomicInteger atomic = LocalTimeConversions.toAtomicInteger(lt, converter);
        int expected = (int) (lt.toNanoOfDay() / 1_000_000);
        assertEquals(expected, atomic.get());
    }

    @Test
    public void testToAtomicLong() {
        Converter converter = createConverter(TimeZone.getDefault());

        LocalTime lt = LocalTime.of(0, 0, 0, 987_654_321);
        AtomicLong atomic = LocalTimeConversions.toAtomicLong(lt, converter);
        long expected = lt.toNanoOfDay() / 1_000_000;
        assertEquals(expected, atomic.get());
    }

    @Test
    public void testToString() {
        Converter converter = createConverter(TimeZone.getDefault());

        LocalTime lt = LocalTime.of(13, 45, 30, 0);
        String expected = lt.format(java.time.format.DateTimeFormatter.ISO_LOCAL_TIME);
        assertEquals(expected, LocalTimeConversions.toString(lt, converter));
    }

    @Test
    public void testToCalendar() {
        TimeZone utc = TimeZone.getTimeZone("UTC");
        Converter converter = createConverter(utc);

        LocalTime lt = LocalTime.of(9, 15, 45, 123_456_789);
        Calendar cal = LocalTimeConversions.toCalendar(lt, converter);

        assertEquals(utc, cal.getTimeZone());
        assertEquals(lt.getHour(), cal.get(Calendar.HOUR_OF_DAY));
        assertEquals(lt.getMinute(), cal.get(Calendar.MINUTE));
        assertEquals(lt.getSecond(), cal.get(Calendar.SECOND));
        assertEquals(lt.getNano() / 1_000_000, cal.get(Calendar.MILLISECOND));
    }

    @Test
    public void testConversionConsistencyAcrossAllMethods() {
        Converter converter = createConverter(TimeZone.getDefault());

        LocalTime lt = LocalTime.of(22, 33, 44, 555_666_777);

        int i = LocalTimeConversions.toInteger(lt, converter);
        long l = LocalTimeConversions.toLong(lt, converter);
        double d = LocalTimeConversions.toDouble(lt, converter);
        BigInteger bi = LocalTimeConversions.toBigInteger(lt, converter);
        BigDecimal bd = LocalTimeConversions.toBigDecimal(lt, converter);
        AtomicInteger ai = LocalTimeConversions.toAtomicInteger(lt, converter);
        AtomicLong al = LocalTimeConversions.toAtomicLong(lt, converter);
        String s = LocalTimeConversions.toString(lt, converter);
        Calendar cal = LocalTimeConversions.toCalendar(lt, converter);
        Map<String, Object> map = LocalTimeConversions.toMap(lt, converter);

        // Verify that numeric conversions are coherent
        assertEquals(l, (long) i);
        assertEquals(l, al.get());
        assertEquals(i, ai.get());

        // Double should be the long divided by 1_000 (ms -> seconds)
        assertEquals(l / 1_000.0, d, 0.000_001);

        // BigInteger should equal nanoOfDay
        assertEquals(BigInteger.valueOf(lt.toNanoOfDay()), bi);

        // BigDecimal should equal nanoOfDay / 1_000_000_000 with scale 9
        assertEquals(0, bd.compareTo(new BigDecimal(lt.toNanoOfDay()).divide(new BigDecimal(1_000_000_000), 9, java.math.RoundingMode.HALF_UP)));

        // String representation must match ISO_LOCAL_TIME
        assertEquals(lt.format(java.time.format.DateTimeFormatter.ISO_LOCAL_TIME), s);

        // Calendar fields must match
        assertEquals(lt.getHour(), cal.get(Calendar.HOUR_OF_DAY));
        assertEquals(lt.getMinute(), cal.get(Calendar.MINUTE));
        assertEquals(lt.getSecond(), cal.get(Calendar.SECOND));
        assertEquals(lt.getNano() / 1_000_000, cal.get(Calendar.MILLISECOND));

        // Map must contain the correct ISO string
        assertEquals(1, map.size());
        assertEquals(lt.toString(), map.get("localTime"));
    }
}
