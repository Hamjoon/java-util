package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;

public class MathUtilities_maximum_8_STest {

    @Test
    public void testMaximum() {
        // Typical mixed values
        BigDecimal[] mixed = {
                new BigDecimal("-10.5"),
                new BigDecimal("3.14"),
                new BigDecimal("2.718")
        };
        assertEquals(new BigDecimal("3.14"), MathUtilities.maximum(mixed));

        // Single element array
        BigDecimal[] single = { new BigDecimal("5") };
        assertEquals(new BigDecimal("5"), MathUtilities.maximum(single));

        // All equal values
        BigDecimal[] equal = {
                new BigDecimal("1"),
                new BigDecimal("1"),
                new BigDecimal("1")
        };
        assertEquals(new BigDecimal("1"), MathUtilities.maximum(equal));

        // Values with zero and negative numbers
        BigDecimal[] zerosAndNegatives = {
                new BigDecimal("-0.001"),
                BigDecimal.ZERO,
                new BigDecimal("-100")
        };
        assertEquals(BigDecimal.ZERO, MathUtilities.maximum(zerosAndNegatives));
    }
}
