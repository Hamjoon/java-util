package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalTimeConversions;
import com.cedarsoftware.util.convert.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.time.LocalTime;

public class LocalTimeConversions_toDouble_4_SBTest {

    @Test
    public void testToDouble() {
        // Arrange – create a mock Converter (the method does not use it, but the signature requires it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Test conversion of midnight (expected 0.0 seconds)
        LocalTime midnight = LocalTime.MIDNIGHT;
        double midnightResult = LocalTimeConversions.toDouble(midnight, mockConverter);
        assertEquals("Midnight should convert to 0.0 seconds", 0.0, midnightResult, 0.0);

        // 2. Test conversion of a typical time with nanosecond precision
        LocalTime sample = LocalTime.of(12, 34, 56, 789_123_456);
        double sampleResult = LocalTimeConversions.toDouble(sample, mockConverter);
        double expected = sample.toNanoOfDay() / 1_000_000_000.0;
        // Use a very small delta because the calculation is exact for the given inputs
        assertEquals("Conversion should match nanosecond‑based seconds value", expected, sampleResult, 1e-12);
    }
}
