package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import org.junit.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class OffsetTimeConversionsTest {

    // a dummy Converter – the methods under test never use it, but the signature requires it
    private static final Converter DUMMY_CONVERTER = new Converter(new ConverterOptions());

    /** Helper to create an OffsetTime with the given components. */
    private static OffsetTime ot(int hour, int minute, int second, int nano, int offsetHours, int offsetMinutes) {
        return OffsetTime.of(hour, minute, second, nano, ZoneOffset.ofHoursMinutes(offsetHours, offsetMinutes));
    }

    @Test
    public void testToString() {
        OffsetTime time = ot(13, 45, 30, 123_456_789, +2, 0);
        String expected = time.format(DateTimeFormatter.ISO_OFFSET_TIME);
        String actual = OffsetTimeConversions.toString(time, DUMMY_CONVERTER);
        assertEquals(expected, actual);
    }

    @Test
    public void testToMap() {
        OffsetTime time = ot(0, 0, 0, 0, 0, 0);
        Map<String, Object> map = OffsetTimeConversions.toMap(time, DUMMY_CONVERTER);
        assertNotNull(map);
        assertEquals(1, map.size());
        // The key is defined in MapConversions.OFFSET_TIME – we don't have that class here,
        // so just verify the value is the string representation of the OffsetTime.
        assertTrue(map.containsValue(time.toString()));
    }

    @Test
    public void testToLongAndToInteger() {
        // 00:00:00+00:00 -> epoch milli 0
        OffsetTime utcMidnight = ot(0, 0, 0, 0, 0, 0);
        long epochMilli = OffsetTimeConversions.toLong(utcMidnight, DUMMY_CONVERTER);
        assertEquals(0L, epochMilli);
        assertEquals(0, OffsetTimeConversions.toInteger(utcMidnight, DUMMY_CONVERTER));

        // 01:02:03.004005006+02:30 -> should be negative because offset pushes it before epoch
        OffsetTime offset = ot(1, 2, 3, 4_005_006, +2, 30);
        long expectedMillis = offset.atDate(LocalDate.of(1970, 1, 1))
                .toInstant()
                .toEpochMilli();
        assertEquals(expectedMillis, OffsetTimeConversions.toLong(offset, DUMMY_CONVERTER));
        assertEquals((int) expectedMillis, OffsetTimeConversions.toInteger(offset, DUMMY_CONVERTER));
    }

    @Test
    public void testToDouble() {
        // 12:34:56.789123456+05:45
        OffsetTime time = ot(12, 34, 56, 789_123_456, +5, 45);
        Instant instant = time.atDate(LocalDate.of(1970, 1, 1)).toInstant();
        double expected = instant.getEpochSecond() + (instant.getNano() / 1_000_000_000.0);
        double actual = OffsetTimeConversions.toDouble(time, DUMMY_CONVERTER);
        assertEquals(expected, actual, 1e-12);
    }

    @Test
    public void testToBigInteger() {
        // 23:59:59.999999999-03:00  (just before next day, negative offset)
        OffsetTime time = ot(23, 59, 59, 999_999_999, -3, 0);
        Instant instant = time.atDate(LocalDate.of(1970, 1, 1)).toInstant();
        BigInteger expected = BigInteger.valueOf(instant.getEpochSecond())
                .multiply(BigInteger.valueOf(1_000_000_000L))
                .add(BigInteger.valueOf(instant.getNano()));
        BigInteger actual = OffsetTimeConversions.toBigInteger(time, DUMMY_CONVERTER);
        assertEquals(expected, actual);
    }

    @Test
    public void testToBigDecimal() {
        // 06:30:15.250000000+00:00
        OffsetTime time = ot(6, 30, 15, 250_000_000, 0, 0);
        Instant instant = time.atDate(LocalDate.of(1970, 1, 1)).toInstant();
        BigDecimal seconds = BigDecimal.valueOf(instant.getEpochSecond());
        BigDecimal nanos = BigDecimal.valueOf(instant.getNano())
                .divide(BigDecimal.valueOf(1_000_000_000L));
        BigDecimal expected = seconds.add(nanos);
        BigDecimal actual = OffsetTimeConversions.toBigDecimal(time, DUMMY_CONVERTER);
        assertEquals(0, expected.compareTo(actual));
    }

    @Test
    public void testToAtomicIntegerAndAtomicLong() {
        // 15:00:00+01:00 -> instant = 1970-01-01T14:00:00Z => epoch millis = 14*60*60*1000 = 50400000
        OffsetTime time = ot(15, 0, 0, 0, +1, 0);
        long expectedMillis = time.atDate(LocalDate.of(1970, 1, 1)).toInstant().toEpochMilli();

        AtomicLong atomicLong = OffsetTimeConversions.toAtomicLong(time, DUMMY_CONVERTER);
        assertEquals(expectedMillis, atomicLong.get());

        AtomicInteger atomicInt = OffsetTimeConversions.toAtomicInteger(time, DUMMY_CONVERTER);
        assertEquals((int) expectedMillis, atomicInt.get());
    }

    @Test
    public void testEdgeCases_NanoPrecision() {
        // 00:00:00.999999999+00:00 – just before the next second
        OffsetTime time = ot(0, 0, 0, 999_999_999, 0, 0);
        Instant instant = time.atDate(LocalDate.of(1970, 1, 1)).toInstant();

        // toLong should be 0 because epoch milli truncates nanos
        assertEquals(0L, OffsetTimeConversions.toLong(time, DUMMY_CONVERTER));

        // toDouble should be 0.999999999
        double expectedDouble = instant.getEpochSecond() + (instant.getNano() / 1_000_000_000.0);
        assertEquals(expectedDouble, OffsetTimeConversions.toDouble(time, DUMMY_CONVERTER), 1e-12);

        // BigInteger should be 999,999,999
        BigInteger expectedBI = BigInteger.valueOf(instant.getEpochSecond())
                .multiply(BigInteger.valueOf(1_000_000_000L))
                .add(BigInteger.valueOf(instant.getNano()));
        assertEquals(expectedBI, OffsetTimeConversions.toBigInteger(time, DUMMY_CONVERTER));

        // BigDecimal should be 0.999999999
        BigDecimal expectedBD = BigDecimal.valueOf(instant.getEpochSecond())
                .add(BigDecimal.valueOf(instant.getNano()).divide(BigDecimal.valueOf(1_000_000_000L)));
        assertEquals(0, expectedBD.compareTo(OffsetTimeConversions.toBigDecimal(time, DUMMY_CONVERTER)));
    }

    @Test(expected = ClassCastException.class)
    public void testInvalidInputThrowsClassCastException() {
        // Pass an object that is not an OffsetTime – the method will cast and throw ClassCastException
        String notAnOffsetTime = "not an offset time";
        OffsetTimeConversions.toLong(notAnOffsetTime, DUMMY_CONVERTER);
    }
}
