package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.math.BigDecimal;

public class MathUtilities_minimum_7_SBTest {

    @Test
    public void testMinimum() {
        // Single element – should be returned unchanged
        BigDecimal single = new BigDecimal("42");
        assertEquals(single, MathUtilities.minimum(single));

        // Multiple elements – should return the smallest value
        BigDecimal a = new BigDecimal("10");
        BigDecimal b = new BigDecimal("5");
        BigDecimal c = new BigDecimal("7");
        assertEquals(b, MathUtilities.minimum(a, b, c));

        // Null entry – should throw IllegalArgumentException
        try {
            MathUtilities.minimum(new BigDecimal("1"), null, new BigDecimal("2"));
            fail("Expected IllegalArgumentException when a null BigDecimal is supplied");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("null BigDecimal"));
        }
    }
}
