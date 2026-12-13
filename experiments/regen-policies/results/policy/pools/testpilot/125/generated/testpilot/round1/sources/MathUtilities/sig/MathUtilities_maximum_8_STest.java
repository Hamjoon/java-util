package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;

public class MathUtilities_maximum_8_STest {

    @Test
    public void testMaximum() {
        // Typical case with mixed positive, negative and duplicate values
        BigDecimal[] mixed = {
                new BigDecimal("1.5"),
                new BigDecimal("3.2"),
                new BigDecimal("-2.0"),
                new BigDecimal("3.2")   // duplicate of the maximum
        };
        BigDecimal maxMixed = MathUtilities.maximum(mixed);
        assertEquals("Maximum of mixed array should be 3.2", new BigDecimal("3.2"), maxMixed);

        // Single‑element array – the element itself should be returned
        BigDecimal[] single = { new BigDecimal("10") };
        BigDecimal maxSingle = MathUtilities.maximum(single);
        assertEquals("Maximum of single‑element array should be the element itself", new BigDecimal("10"), maxSingle);

        // All negative values – the least negative (closest to zero) is the maximum
        BigDecimal[] allNegative = {
                new BigDecimal("-5"),
                new BigDecimal("-1"),
                new BigDecimal("-3")
        };
        BigDecimal maxNegative = MathUtilities.maximum(allNegative);
        assertEquals("Maximum of all‑negative array should be -1", new BigDecimal("-1"), maxNegative);
    }
}
