package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import java.math.BigDecimal;
import static org.junit.Assert.*;

public class MathUtilities_minimum_7_SDTest {

    @Test
    public void testMinimum() {
        // Typical case with mixed positive, negative and zero values
        BigDecimal[] mixed = {
                new BigDecimal("5.5"),
                new BigDecimal("-2.3"),
                new BigDecimal("0"),
                new BigDecimal("5.5")
        };
        assertEquals(new BigDecimal("-2.3"), MathUtilities.minimum(mixed));

        // Single‑element array should return that element
        BigDecimal[] single = { new BigDecimal("10") };
        assertEquals(new BigDecimal("10"), MathUtilities.minimum(single));

        // All equal values – the method should return that value
        BigDecimal[] equal = {
                new BigDecimal("3.14"),
                new BigDecimal("3.14"),
                new BigDecimal("3.14")
        };
        assertEquals(new BigDecimal("3.14"), MathUtilities.minimum(equal));
    }
}
