package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;

public class MathUtilities_minimum_7_SBUTest {

    @Test
    public void testMinimum() {
        // 1. Typical case with multiple values
        BigDecimal[] many = {
                new BigDecimal("5.5"),
                new BigDecimal("2.2"),
                new BigDecimal("9.9")
        };
        BigDecimal expectedMin = new BigDecimal("2.2");
        assertEquals("Minimum of multiple values should be the smallest element",
                expectedMin, MathUtilities.minimum(many));

        // 2. Single element case – should return the element itself
        BigDecimal single = new BigDecimal("123.45");
        assertSame("Single-element array should return the same instance",
                single, MathUtilities.minimum(single));

        // 3. Null entry should cause IllegalArgumentException
        try {
            MathUtilities.minimum(new BigDecimal("1.0"), null, new BigDecimal("2.0"));
            fail("Expected IllegalArgumentException when a null BigDecimal is supplied");
        } catch (IllegalArgumentException e) {
            // Expected exception – verify message contains hint about null entry
            assertTrue(e.getMessage().contains("null BigDecimal"));
        }
    }
}
