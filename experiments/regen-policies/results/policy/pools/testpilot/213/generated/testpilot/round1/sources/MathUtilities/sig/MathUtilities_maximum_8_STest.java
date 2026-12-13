package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;

public class MathUtilities_maximum_8_STest {

    @Test
    public void testMaximum() {
        // 1. Typical case with mixed positive, negative and zero values
        BigDecimal[] mixed = {
                new BigDecimal("-10.5"),
                new BigDecimal("0"),
                new BigDecimal("3.14"),
                new BigDecimal("2.718")
        };
        BigDecimal maxMixed = MathUtilities.maximum(mixed);
        assertEquals(new BigDecimal("3.14"), maxMixed);

        // 2. Single‑element array – the method should return that element
        BigDecimal[] single = { new BigDecimal("-123.456") };
        assertEquals(new BigDecimal("-123.456"), MathUtilities.maximum(single));

        // 3. All elements equal (different scales) – any of them is a correct maximum
        BigDecimal[] equal = {
                new BigDecimal("5.00"),
                new BigDecimal("5.0"),
                new BigDecimal("5")
        };
        BigDecimal maxEqual = MathUtilities.maximum(equal);
        // Using compareTo to ignore scale differences
        assertTrue(maxEqual.compareTo(new BigDecimal("5")) == 0);
    }
}
