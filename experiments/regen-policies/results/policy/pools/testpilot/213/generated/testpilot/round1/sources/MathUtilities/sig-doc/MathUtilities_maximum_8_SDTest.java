package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;

public class MathUtilities_maximum_8_SDTest {

    @Test
    public void testMaximum() {
        // Normal case: mixed positive, negative and zero values
        BigDecimal[] mixed = {
                new BigDecimal("1.5"),
                new BigDecimal("-2.3"),
                new BigDecimal("0"),
                new BigDecimal("10"),
                new BigDecimal("10.0")   // same numeric value as 10 but different scale
        };
        BigDecimal maxMixed = MathUtilities.maximum(mixed);
        // The numeric maximum should be 10 (scale is irrelevant for the comparison)
        assertEquals(0, maxMixed.compareTo(new BigDecimal("10")));

        // Single‑element array – the method should return that element unchanged
        BigDecimal[] single = { new BigDecimal("-5") };
        BigDecimal maxSingle = MathUtilities.maximum(single);
        assertEquals(0, maxSingle.compareTo(new BigDecimal("-5")));

        // Null array – the contract of the utility method is to throw NPE
        try {
            MathUtilities.maximum((BigDecimal[]) null);
            fail("Expected NullPointerException when passing null array");
        } catch (NullPointerException expected) {
            // expected exception – test passes
        }
    }
}
