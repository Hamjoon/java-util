package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.math.BigDecimal;

public class MathUtilities_maximum_8_SBTest {

    @Test
    public void testMaximum() {
        // Single element – should return the element itself
        BigDecimal single = new BigDecimal("10");
        assertEquals(single, MathUtilities.maximum(single));

        // Multiple elements – should return the greatest value
        BigDecimal a = new BigDecimal("3");
        BigDecimal b = new BigDecimal("7");
        BigDecimal c = new BigDecimal("5");
        assertEquals(b, MathUtilities.maximum(a, b, c));

        // Null entry – should throw IllegalArgumentException
        try {
            MathUtilities.maximum(a, null, c);
            fail("Expected IllegalArgumentException when a null BigDecimal is passed");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("Cannot pass null"));
        }
    }
}
