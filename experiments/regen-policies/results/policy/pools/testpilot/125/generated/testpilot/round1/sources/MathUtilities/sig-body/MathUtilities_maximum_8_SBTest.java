package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.math.BigDecimal;

public class MathUtilities_maximum_8_SBTest {

    @Test
    public void testMaximum() {
        // 1. Multiple values – should return the greatest BigDecimal
        BigDecimal[] many = {
                new BigDecimal("1.5"),
                new BigDecimal("3.2"),
                new BigDecimal("-0.7")
        };
        BigDecimal expectedMax = new BigDecimal("3.2");
        BigDecimal actualMax = MathUtilities.maximum(many);
        assertEquals("Maximum of multiple values is incorrect", expectedMax, actualMax);

        // 2. Single value – should return that value unchanged
        BigDecimal[] single = { new BigDecimal("5.00") };
        BigDecimal singleResult = MathUtilities.maximum(single);
        assertEquals("Maximum of a single-element array should be the element itself", single[0], singleResult);

        // 3. Null entry – should throw IllegalArgumentException
        BigDecimal[] withNull = { new BigDecimal("2.0"), null, new BigDecimal("4.0") };
        try {
            MathUtilities.maximum(withNull);
            fail("Expected IllegalArgumentException when a null entry is supplied");
        } catch (IllegalArgumentException e) {
            // Expected exception – verify message (optional)
            assertTrue(e.getMessage().contains("null BigDecimal"));
        }
    }
}
