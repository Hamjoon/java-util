package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalTime;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class LocalTimeConversions_toBigDecimal_6_SBTest {

    @Test
    public void testToBigDecimal() {
        // Arrange – a typical time with nanosecond precision
        LocalTime time = LocalTime.of(12, 34, 56, 789_123_456);
        Converter mockConverter = Mockito.mock(Converter.class);

        // Expected value: nanoseconds of day divided by 1_000_000_000 with scale 9, HALF_UP rounding
        BigDecimal expected = new BigDecimal(time.toNanoOfDay())
                .divide(BigDecimal.valueOf(1_000_000_000L), 9, RoundingMode.HALF_UP);

        // Act
        BigDecimal actual = LocalTimeConversions.toBigDecimal(time, mockConverter);

        // Assert
        assertEquals("BigDecimal conversion for a regular time is incorrect", expected, actual);

        // Additional check – midnight should produce 0.000000000
        LocalTime midnight = LocalTime.MIDNIGHT;
        BigDecimal expectedMidnight = new BigDecimal(midnight.toNanoOfDay())
                .divide(BigDecimal.valueOf(1_000_000_000L), 9, RoundingMode.HALF_UP);
        BigDecimal actualMidnight = LocalTimeConversions.toBigDecimal(midnight, mockConverter);
        assertEquals("BigDecimal conversion for midnight is incorrect", expectedMidnight, actualMidnight);
    }
}
