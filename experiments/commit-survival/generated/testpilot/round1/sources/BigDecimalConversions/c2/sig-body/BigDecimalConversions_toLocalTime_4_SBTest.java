package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.math.BigDecimal;
import java.time.LocalTime;

/**
 * Tests for {@link BigDecimalConversions#toLocalTime(Object, Converter)}.
 */
public class BigDecimalConversions_toLocalTime_4_SBTest {

    @Test
    public void testToLocalTime() {
        // Arrange – a mock Converter (the method does not use it, but the signature requires it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // ---- Valid conversions -------------------------------------------------
        // 0 seconds → 00:00:00.000000000
        BigDecimal zero = new BigDecimal("0");
        LocalTime ltZero = BigDecimalConversions.toLocalTime(zero, mockConverter);
        assertEquals(LocalTime.MIDNIGHT, ltZero);

        // 1.5 seconds → 00:00:01.500000000
        BigDecimal oneAndHalf = new BigDecimal("1.5");
        LocalTime ltOneAndHalf = BigDecimalConversions.toLocalTime(oneAndHalf, mockConverter);
        assertEquals(LocalTime.of(0, 0, 1, 500_000_000), ltOneAndHalf);

        // Maximum allowed value (one day minus one nanosecond)
        BigDecimal max = new BigDecimal("86399.999999999");
        LocalTime ltMax = BigDecimalConversions.toLocalTime(max, mockConverter);
        assertEquals(LocalTime.of(23, 59, 59, 999_999_999), ltMax);

        // ---- Invalid conversions ------------------------------------------------
        // Negative value should cause IllegalArgumentException
        BigDecimal negative = new BigDecimal("-0.1");
        try {
            BigDecimalConversions.toLocalTime(negative, mockConverter);
            fail("Expected IllegalArgumentException for negative input");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("must be >= 0 && <= 86399.999999999"));
        }

        // Value greater than the maximum allowed should also cause IllegalArgumentException
        BigDecimal tooLarge = new BigDecimal("86400");
        try {
            BigDecimalConversions.toLocalTime(tooLarge, mockConverter);
            fail("Expected IllegalArgumentException for input exceeding the day length");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("must be >= 0 && <= 86399.999999999"));
        }
    }
}
