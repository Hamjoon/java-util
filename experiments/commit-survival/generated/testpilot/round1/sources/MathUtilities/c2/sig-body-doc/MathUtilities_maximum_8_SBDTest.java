package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.math.BigDecimal;

public class MathUtilities_maximum_8_SBDTest {

    @Test
    public void testMaximum() {
        // 1. Normal case with several values (different signs, scales, and duplicates)
        BigDecimal[] mixed = {
                new BigDecimal("1.23"),
                new BigDecimal("4.56"),
                new BigDecimal("-2.00"),
                new BigDecimal("4.560")   // same numeric value as 4.56 but different scale
        };
        BigDecimal result = MathUtilities.maximum(mixed);
        // The numeric value should be 4.56 (or 4.560 – both compare equal)
        assertTrue("Maximum should be 4.56 (numeric)", result.compareTo(new BigDecimal("4.56")) == 0);
        // Ensure the returned instance is one of the original array elements
        assertThat("Returned instance should be one of the inputs",
                result, Matchers.isOneOf(mixed));

        // 2. Single‑element array – should return that element unchanged
        BigDecimal[] single = { new BigDecimal("123.45") };
        assertSame("Single element array should return the same instance",
                single[0], MathUtilities.maximum(single));

        // 3. Null entry – should throw IllegalArgumentException with the expected message
        try {
            MathUtilities.maximum(new BigDecimal[]{new BigDecimal("1.0"), null, new BigDecimal("2.0")});
            fail("Expected IllegalArgumentException when a null entry is present");
        } catch (IllegalArgumentException e) {
            assertEquals("Cannot pass null BigDecimal entry to maximum()", e.getMessage());
        }

        // 4. All negative values – the least negative (closest to zero) is the maximum
        BigDecimal[] negatives = {
                new BigDecimal("-10"),
                new BigDecimal("-0.5"),
                new BigDecimal("-3.14")
        };
        assertEquals("Maximum of all negatives should be -0.5",
                new BigDecimal("-0.5"), MathUtilities.maximum(negatives));
    }
}
