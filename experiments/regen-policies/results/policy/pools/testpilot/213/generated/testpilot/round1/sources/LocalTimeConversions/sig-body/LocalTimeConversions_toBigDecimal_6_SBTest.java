package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.LocalTimeConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.time.LocalTime;
import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Tests for {@link LocalTimeConversions#toBigDecimal(Object, Converter)}.
 */
public class LocalTimeConversions_toBigDecimal_6_SBTest {

    @Test
    public void testToBigDecimal() {
        // Arrange: a LocalTime with a known nanosecond‑of‑day value
        LocalTime lt = LocalTime.of(12, 34, 56, 789_123_456); // 12:34:56.789123456
        // Mock a Converter – the implementation does not use it, but the signature requires it
        Converter mockConverter = Mockito.mock(Converter.class);

        // Act: invoke the method under test
        BigDecimal result = LocalTimeConversions.toBigDecimal(lt, mockConverter);

        // Expected value: seconds since midnight with 9‑digit fractional part
        // 12h = 43200s, 34m = 2040s, 56s = 56s → total whole seconds = 45296
        // Fractional part = 0.789123456
        BigDecimal expected = new BigDecimal("45296.789123456");

        // Assert: the result matches the expected BigDecimal exactly
        assertEquals("BigDecimal conversion of LocalTime is incorrect", expected, result);
        // Additionally, verify scale and rounding mode (scale should be 9)
        assertEquals("Scale should be 9", 9, result.scale());
        // Ensure the mock was not interacted with (method does not use the converter)
        Mockito.verifyZeroInteractions(mockConverter);
    }
}
