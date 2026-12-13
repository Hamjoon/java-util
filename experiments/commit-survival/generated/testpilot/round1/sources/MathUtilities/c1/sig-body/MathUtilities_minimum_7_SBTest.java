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
        // Normal case: multiple values, verify the smallest is returned
        BigDecimal v1 = new BigDecimal("10.5");
        BigDecimal v2 = new BigDecimal("2.3");
        BigDecimal v3 = new BigDecimal("7.8");
        BigDecimal result = MathUtilities.minimum(v1, v2, v3);
        assertEquals("Minimum of [10.5, 2.3, 7.8] should be 2.3", v2, result);

        // Single‑value case: should return the value itself
        BigDecimal single = new BigDecimal("-5");
        assertEquals("Minimum of a single element should be the element itself", single,
                MathUtilities.minimum(single));

        // Null entry in the array should cause IllegalArgumentException
        try {
            MathUtilities.minimum(v1, null, v3);
            fail("Expected IllegalArgumentException when a null entry is supplied");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("Cannot passed null"));
        }

        // Single null argument should also cause IllegalArgumentException
        try {
            MathUtilities.minimum((BigDecimal) null);
            fail("Expected IllegalArgumentException when the sole argument is null");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("Cannot passed null"));
        }
    }
}
