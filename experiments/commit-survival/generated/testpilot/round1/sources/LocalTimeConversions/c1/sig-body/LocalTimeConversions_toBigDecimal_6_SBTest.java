package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.time.LocalTime;

/**
 * Tests for {@link LocalTimeConversions#toBigDecimal(Object, Converter)}.
 */
public class LocalTimeConversions_toBigDecimal_6_SBTest {

    @Test
    public void testToBigDecimal() {
        // Arrange – a mock Converter (the method does not use it, but the signature requires it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Normal time with nanosecond precision
        LocalTime time = LocalTime.of(12, 34, 56, 789_123_456);
        BigDecimal actual = LocalTimeConversions.toBigDecimal(time, mockConverter);
        // Expected seconds = 12*3600 + 34*60 + 56 = 45296
        // Expected value = 45296.789123456 (scale 9)
        BigDecimal expected = new BigDecimal("45296.789123456");
        assertEquals("BigDecimal conversion for a typical LocalTime is incorrect", expected, actual);

        // 2. Midnight (00:00:00.000000000) – should yield 0 with scale 9
        LocalTime midnight = LocalTime.MIDNIGHT;
        BigDecimal actualMidnight = LocalTimeConversions.toBigDecimal(midnight, mockConverter);
        BigDecimal expectedMidnight = BigDecimal.ZERO.setScale(9); // 0.000000000
        assertEquals("BigDecimal conversion for MIDNIGHT is incorrect", expectedMidnight, actualMidnight);

        // 3. Passing a non‑LocalTime object should result in a ClassCastException
        try {
            LocalTimeConversions.toBigDecimal("not a LocalTime", mockConverter);
            fail("Expected ClassCastException when converting a non‑LocalTime object");
        } catch (ClassCastException e) {
            // Expected exception – test passes
        }
    }
}
