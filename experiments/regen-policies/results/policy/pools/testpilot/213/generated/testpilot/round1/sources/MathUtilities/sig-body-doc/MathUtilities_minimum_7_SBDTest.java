package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;

public class MathUtilities_minimum_7_SBDTest {

    @Test
    public void testMinimum() {
        // Normal case: multiple values
        BigDecimal[] values = new BigDecimal[] {
                new BigDecimal("5.5"),
                new BigDecimal("2.2"),
                new BigDecimal("9.9")
        };
        BigDecimal result = MathUtilities.minimum(values);
        assertEquals("Minimum of [5.5, 2.2, 9.9] should be 2.2", new BigDecimal("2.2"), result);

        // Edge case: single element array
        BigDecimal[] single = new BigDecimal[] { new BigDecimal("-3.14") };
        assertEquals("Minimum of single-element array should be the element itself",
                new BigDecimal("-3.14"), MathUtilities.minimum(single));

        // Error case: array containing a null entry should throw IllegalArgumentException
        BigDecimal[] withNull = new BigDecimal[] {
                new BigDecimal("1.0"),
                null,
                new BigDecimal("2.0")
        };
        try {
            MathUtilities.minimum(withNull);
            fail("Expected IllegalArgumentException when array contains null");
        } catch (IllegalArgumentException e) {
            assertEquals("Cannot passed null BigDecimal entry to minimum()", e.getMessage());
        }
    }
}
