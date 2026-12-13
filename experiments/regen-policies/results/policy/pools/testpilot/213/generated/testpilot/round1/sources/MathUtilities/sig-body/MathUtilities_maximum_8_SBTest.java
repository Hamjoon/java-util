package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;

public class MathUtilities_maximum_8_SBTest {

    @Test
    public void testMaximum() {
        // Test normal case with multiple values, including duplicates and negatives
        BigDecimal[] manyValues = new BigDecimal[] {
                new BigDecimal("1.5"),
                new BigDecimal("3.2"),
                new BigDecimal("-0.7"),
                new BigDecimal("3.2")   // duplicate of the max to ensure max() works correctly
        };
        BigDecimal result = MathUtilities.maximum(manyValues);
        assertEquals("Maximum of manyValues should be 3.2", new BigDecimal("3.2"), result);

        // Test the single‑element shortcut path
        BigDecimal[] single = new BigDecimal[] { new BigDecimal("42") };
        assertEquals("Maximum of a single‑element array should be the element itself",
                new BigDecimal("42"), MathUtilities.maximum(single));

        // Test that a null entry causes IllegalArgumentException
        BigDecimal[] withNull = new BigDecimal[] { new BigDecimal("5"), null, new BigDecimal("2") };
        try {
            MathUtilities.maximum(withNull);
            fail("Expected IllegalArgumentException when a null entry is present");
        } catch (IllegalArgumentException e) {
            assertEquals("Cannot pass null BigDecimal entry to maximum()", e.getMessage());
        }
    }
}
