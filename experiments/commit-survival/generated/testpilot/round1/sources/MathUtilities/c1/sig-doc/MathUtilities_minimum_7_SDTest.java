package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;

/**
 * Tests for {@link MathUtilities#minimum(BigDecimal...)}.
 */
public class MathUtilities_minimum_7_SDTest {

    @Test
    public void testMinimum() {
        // Typical case: mixed positive, negative and zero values
        BigDecimal[] mixed = {
                new BigDecimal("5.5"),
                new BigDecimal("-2.3"),
                new BigDecimal("0")
        };
        BigDecimal minMixed = MathUtilities.minimum(mixed);
        assertEquals("The minimum of mixed values should be -2.3", new BigDecimal("-2.3"), minMixed);

        // Edge case: single‑element array should return that element
        BigDecimal single = new BigDecimal("42");
        BigDecimal minSingle = MathUtilities.minimum(single);
        assertEquals("The minimum of a single‑element array should be the element itself", single, minSingle);
    }
}
