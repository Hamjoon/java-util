package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import java.math.BigDecimal;
import java.time.LocalTime;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class LocalTimeConversions_toBigDecimal_6_SBTest {

    @Test
    public void testToBigDecimal() {
        // Arrange
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1) Typical time with nanosecond precision
        LocalTime time = LocalTime.of(1, 2, 3, 123_456_789);
        // Expected: 1 hour = 3600 s, 2 min = 120 s, 3 s = 3 s → 3723 s
        // Total nanoseconds = 3723 * 1_000_000_000 + 123_456_789 = 3_723_123_456_789
        // Dividing by 1_000_000_000 with scale 9 → 3723.123456789
        BigDecimal expected = new BigDecimal("3723.123456789");

        // Act
        BigDecimal actual = LocalTimeConversions.toBigDecimal(time, mockConverter);

        // Assert
        assertEquals("Conversion of typical LocalTime failed", expected, actual);

        // 2) Edge case: midnight (00:00:00.000000000)
        LocalTime midnight = LocalTime.MIDNIGHT;
        BigDecimal expectedMidnight = new BigDecimal("0.000000000");

        BigDecimal actualMidnight = LocalTimeConversions.toBigDecimal(midnight, mockConverter);

        assertEquals("Conversion of midnight LocalTime failed", expectedMidnight, actualMidnight);
    }
}
