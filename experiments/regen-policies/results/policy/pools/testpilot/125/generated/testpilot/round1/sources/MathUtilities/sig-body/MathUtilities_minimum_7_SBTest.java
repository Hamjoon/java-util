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
        // Normal case with several values
        BigDecimal a = new BigDecimal("10.5");
        BigDecimal b = new BigDecimal("2.3");
        BigDecimal c = new BigDecimal("7.8");
        BigDecimal min = MathUtilities.minimum(a, b, c);
        assertEquals(new BigDecimal("2.3"), min);

        // Single‑element array should return that element unchanged
        assertEquals(new BigDecimal("5"), MathUtilities.minimum(new BigDecimal("5")));

        // Null entry must cause IllegalArgumentException
        try {
            MathUtilities.minimum(a, null, c);
            fail("Expected IllegalArgumentException when a null BigDecimal is passed");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("Cannot passed null"));
        }
    }
}
