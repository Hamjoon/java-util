package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.OffsetTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.ConverterOptions;
import com.cedarsoftware.util.convert.MapConversions;
import org.junit.Test;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.OffsetTime;
import java.time.ZoneOffset;
import java.time.LocalDate;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.Assert.*;

public class OffsetTimeConversionsTest {

    /** Helper to create a generic Converter that does not interfere with the static methods under test. */
    private static Converter createConverter() {
        // The Converter class only needs a ConverterOptions instance; the default ctor is sufficient.
        return new Converter(new ConverterOptions());
    }

    @Test
    public void toStringProducesIsoOffsetTime() {
        Converter converter = createConverter();

        OffsetTime ot = OffsetTime.of(13, 45, 30, 123_456_789, ZoneOffset.ofHoursMinutes(5, 30));
        String result = OffsetTimeConversions.toString(ot, converter);

        assertEquals("13:45:30.123456789+05:30", result);
    }

    @Test
    public void toMapContainsCorrectKeyAndValue() {
        Converter converter = createConverter();

        OffsetTime ot = OffsetTime.of(23, 59, 59, 0, ZoneOffset.UTC);
        Map<String, Object> map = OffsetTimeConversions.toMap(ot, converter);

        assertNotNull(map);
        assertEquals(1, map.size());
        assertTrue(map.containsKey(MapConversions.OFFSET_TIME));
        assertEquals(ot.toString(), map.get(MapConversions.OFFSET_TIME));
    }

    @Test
    public void toLongAndToIntegerHandleDifferentOffsets() {
        Converter converter = createConverter();

        // UTC midnight -> epoch 0
        OffsetTime utcMidnight = OffsetTime.of(0, 0, 0, 0, ZoneOffset.UTC);
        long utcMillis = OffsetTimeConversions.toLong(utcMidnight, converter);
        int utcInt = OffsetTimeConversions.toInteger(utcMidnight, converter);
        assertEquals(0L, utcMillis);
        assertEquals(0, utcInt);

        // 02:00 with +02:00 offset -> instant is 1970-01-01T00:00Z => epoch 0
        OffsetTime plusTwo = OffsetTime.of(2, 0, 0, 0, ZoneOffset.ofHours(2));
        long plusTwoMillis = OffsetTimeConversions.toLong(plusTwo, converter);
        assertEquals(0L, plusTwoMillis);
        assertEquals(0, OffsetTimeConversions.toInteger(plusTwo, converter));

        // 00:00 with +02:00 offset -> instant is 1969-12-31T22:00Z => epoch -7200000 ms
        OffsetTime offsetPositive = OffsetTime.of(0, 0, 0, 0, ZoneOffset.ofHours(2));
        long posMillis = OffsetTimeConversions.toLong(offsetPositive, converter);
        assertEquals(-7_200_000L, posMillis);
        assertEquals(-7_200_000, OffsetTimeConversions.toInteger(offsetPositive, converter));

        // 00:00 with -03:00 offset -> instant is 1970-01-01T03:00Z => epoch 10_800_000 ms
        OffsetTime offsetNegative = OffsetTime.of(0, 0, 0, 0, ZoneOffset.ofHours(-3));
        long negMillis = OffsetTimeConversions.toLong(offsetNegative, converter);
        assertEquals(10_800_000L, negMillis);
        assertEquals(10_800_000, OffsetTimeConversions.toInteger(offsetNegative, converter));
    }

    @Test
    public void toDoubleCalculatesExactSecondsWithNanos() {
        Converter converter = createConverter();

        // 01:23:45.500 with UTC offset
        OffsetTime ot = OffsetTime.of(1, 23, 45, 500_000_000, ZoneOffset.UTC);
        double dbl = OffsetTimeConversions.toDouble(ot, converter);

        // Expected: (1*3600 + 23*60 + 45) = 5025 seconds + 0.5 = 5025.5
        assertEquals(5025.5, dbl, 0.000000001);
    }

    @Test
    public void toBigIntegerMatchesEpochNanoseconds() {
        Converter converter = createConverter();

        // 12:34:56.789012345 with +01:00 offset
        OffsetTime ot = OffsetTime.of(12, 34, 56, 789_012_345, ZoneOffset.ofHours(1));
        // Compute expected epoch nanoseconds manually
        Instant instant = ot.atDate(LocalDate.of(1970, 1, 1)).toInstant();
        BigInteger expected = BigInteger.valueOf(instant.getEpochSecond())
                .multiply(BigInteger.valueOf(1_000_000_000L))
                .add(BigInteger.valueOf(instant.getNano()));

        BigInteger result = OffsetTimeConversions.toBigInteger(ot, converter);
        assertEquals(expected, result);
    }

    @Test
    public void toBigDecimalPreservesFractionalSeconds() {
        Converter converter = createConverter();

        // 23:59:59.999999999 with UTC offset (just before epoch +1 day)
        OffsetTime ot = OffsetTime.of(23, 59, 59, 999_999_999, ZoneOffset.UTC);
        BigDecimal bd = OffsetTimeConversions.toBigDecimal(ot, converter);

        // Expected seconds: 86_399 (23*3600 + 59*60 + 59)
        // Fractional part: 0.999999999
        BigDecimal expected = BigDecimal.valueOf(86_399).add(
                new BigDecimal("0.999999999"));

        assertEquals(0, bd.compareTo(expected));
    }

    @Test
    public void toAtomicIntegerAndAtomicLongReflectLongValue() {
        Converter converter = createConverter();

        // 00:00:01.250 with UTC offset => 1250 ms
        OffsetTime ot = OffsetTime.of(0, 0, 1, 250_000_000, ZoneOffset.UTC);
        long expectedMillis = OffsetTimeConversions.toLong(ot, converter);

        AtomicInteger atomicInt = OffsetTimeConversions.toAtomicInteger(ot, converter);
        AtomicLong atomicLong = OffsetTimeConversions.toAtomicLong(ot, converter);

        assertEquals((int) expectedMillis, atomicInt.get());
        assertEquals(expectedMillis, atomicLong.get());
    }

    @Test
    public void conversionMethodsHandleNegativeEpochsCorrectly() {
        Converter converter = createConverter();

        // 00:00 with -05:00 offset => instant 1970-01-01T05:00Z => +18_000_000 ms
        OffsetTime ot = OffsetTime.of(0, 0, 0, 0, ZoneOffset.ofHours(-5));
        long millis = OffsetTimeConversions.toLong(ot, converter);
        assertEquals(18_000_000L, millis);

        double dbl = OffsetTimeConversions.toDouble(ot, converter);
        assertEquals(18_000_000 / 1000.0, dbl, 0.000001);

        BigInteger bi = OffsetTimeConversions.toBigInteger(ot, converter);
        BigInteger expectedBi = BigInteger.valueOf(18_000L).multiply(BigInteger.valueOf(1_000_000L));
        // 18_000_000 ms = 18_000 seconds * 1_000_000_000 + 0 nanos
        expectedBi = BigInteger.valueOf(18_000L).multiply(BigInteger.valueOf(1_000_000_000L));
        assertEquals(expectedBi, bi);

        BigDecimal bd = OffsetTimeConversions.toBigDecimal(ot, converter);
        BigDecimal expectedBd = BigDecimal.valueOf(18_000L);
        assertEquals(0, bd.compareTo(expectedBd));
    }
}
