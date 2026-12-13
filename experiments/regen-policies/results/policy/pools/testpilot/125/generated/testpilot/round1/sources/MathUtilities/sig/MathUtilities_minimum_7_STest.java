package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;

public class MathUtilities_minimum_7_STest {

    @Test
    public void testMinimum() {
        // Test a typical array with positive, negative and zero values
        BigDecimal[] mixedValues = {
                new BigDecimal("5.5"),
                new BigDecimal("-2.3"),
                new BigDecimal("0"),
                new BigDecimal("5.5")
        };
        BigDecimal expectedMin = new BigDecimal("-2.3");
        assertEquals("The minimum of mixedValues should be -2.3", expectedMin, MathUtilities.minimum(mixedValues));

        // Test an array containing a single element – the method should return that element
        BigDecimal[] singleValue = { new BigDecimal("42") };
        assertEquals("The minimum of a single‑element array should be the element itself",
                new BigDecimal("42"), MathUtilities.minimum(singleValue));
    }
}
