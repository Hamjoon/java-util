package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;

/**
 * Tests for {@link MathUtilities#minimum(BigDecimal...)}.
 */
public class MathUtilities_minimum_7_STest {

    @Test
    public void testMinimum() {
        // Typical case: mixed positive, negative and zero values
        BigDecimal[] mixed = {
                new BigDecimal("5.5"),
                new BigDecimal("-2.3"),
                new BigDecimal("0"),
                new BigDecimal("5.5")
        };
        BigDecimal result = MathUtilities.minimum(mixed);
        assertEquals("The minimum of mixed values should be -2.3", new BigDecimal("-2.3"), result);

        // Single‑element array should return that element unchanged
        BigDecimal[] single = { new BigDecimal("10") };
        assertEquals("The minimum of a single‑element array should be the element itself",
                new BigDecimal("10"), MathUtilities.minimum(single));

        // Null array should result in a NullPointerException (as per typical contract)
        try {
            MathUtilities.minimum((BigDecimal[]) null);
            fail("Expected NullPointerException when passing a null array");
        } catch (NullPointerException expected) {
            // Expected exception – test passes
        }
    }
}
