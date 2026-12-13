package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;

public class MathUtilities_maximum_8_SDUTest {

    @Test
    public void testMaximum() {
        // Mixed positive, negative and duplicate values
        BigDecimal[] mixed = {
                new BigDecimal("1.5"),
                new BigDecimal("2.5"),
                new BigDecimal("-3.0"),
                new BigDecimal("2.5")
        };
        BigDecimal maxMixed = MathUtilities.maximum(mixed);
        assertEquals(new BigDecimal("2.5"), maxMixed);

        // Single‑element array should return that element
        BigDecimal[] single = { new BigDecimal("-10") };
        assertEquals(new BigDecimal("-10"), MathUtilities.maximum(single));

        // All equal values – the result should be that same value
        BigDecimal[] equal = { new BigDecimal("5"), new BigDecimal("5") };
        assertEquals(new BigDecimal("5"), MathUtilities.maximum(equal));
    }
}
