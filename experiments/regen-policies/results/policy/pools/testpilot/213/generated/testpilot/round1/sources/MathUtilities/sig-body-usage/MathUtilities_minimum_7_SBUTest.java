package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.math.BigDecimal;

public class MathUtilities_minimum_7_SBUTest {

    @Test
    public void testMinimum() {
        // ----- normal case: multiple values -----
        BigDecimal v1 = new BigDecimal("5.5");
        BigDecimal v2 = new BigDecimal("2.2");
        BigDecimal v3 = new BigDecimal("9.9");
        BigDecimal min = MathUtilities.minimum(v1, v2, v3);
        assertEquals("Minimum of [5.5,2.2,9.9] should be 2.2", v2, min);

        // ----- single element case -----
        BigDecimal single = new BigDecimal("-1.23");
        // The method should return the same instance when only one element is supplied
        assertSame("Single element should be returned unchanged", single,
                MathUtilities.minimum(single));

        // ----- null entry should raise IllegalArgumentException -----
        try {
            MathUtilities.minimum(new BigDecimal("1.0"), null, new BigDecimal("2.0"));
            fail("Expected IllegalArgumentException when a null BigDecimal is supplied");
        } catch (IllegalArgumentException e) {
            // Verify that the exception message mentions the null entry
            assertThat(e.getMessage(), Matchers.containsString("null BigDecimal"));
        }
    }
}
