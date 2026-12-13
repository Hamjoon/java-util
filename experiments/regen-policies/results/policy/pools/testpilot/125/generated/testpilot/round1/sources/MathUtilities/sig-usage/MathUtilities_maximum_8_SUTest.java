package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;

/**
 * Tests for {@link MathUtilities#maximum(BigDecimal...)}.
 */
public class MathUtilities_maximum_8_SUTest {

    @Test
    public void testMaximum() {
        // Test a typical mixed set of values, including negative, zero and positive numbers.
        BigDecimal[] mixed = {
                new BigDecimal("-10.5"),
                new BigDecimal("0"),
                new BigDecimal("5.25"),
                new BigDecimal("5.2")
        };
        BigDecimal resultMixed = MathUtilities.maximum(mixed);
        assertEquals("Maximum of mixed values should be 5.25", new BigDecimal("5.25"), resultMixed);

        // Test that a single‑element array returns that element unchanged.
        BigDecimal[] single = { new BigDecimal("42.42") };
        BigDecimal resultSingle = MathUtilities.maximum(single);
        assertEquals("Maximum of a single‑element array should be the element itself", new BigDecimal("42.42"), resultSingle);

        // Test that the method correctly handles values with different scales.
        BigDecimal[] scales = {
                new BigDecimal("1.00"),
                new BigDecimal("1.0"),
                new BigDecimal("1")
        };
        BigDecimal resultScales = MathUtilities.maximum(scales);
        // All are numerically equal; the implementation should return one of them.
        // We assert that the returned value is numerically equal to the expected maximum.
        assertTrue("Returned value should be numerically equal to 1", resultScales.compareTo(new BigDecimal("1")) == 0);
    }
}
