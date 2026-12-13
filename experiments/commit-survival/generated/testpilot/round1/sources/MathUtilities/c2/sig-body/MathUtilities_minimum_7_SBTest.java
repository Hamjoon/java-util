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
        // Normal case: multiple values
        BigDecimal[] many = {
                new BigDecimal("5.5"),
                new BigDecimal("2.2"),
                new BigDecimal("9.9")
        };
        assertEquals(new BigDecimal("2.2"), MathUtilities.minimum(many));

        // Single non‑null value
        assertEquals(new BigDecimal("3.14"),
                MathUtilities.minimum(new BigDecimal[]{new BigDecimal("3.14")}));

        // Null entry in array should throw IllegalArgumentException
        try {
            MathUtilities.minimum(new BigDecimal[]{new BigDecimal("1"), null});
            fail("Expected IllegalArgumentException for null entry");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("Cannot passed null"));
        }

        // Single null element should also throw IllegalArgumentException
        try {
            MathUtilities.minimum(new BigDecimal[]{null});
            fail("Expected IllegalArgumentException for null entry");
        } catch (IllegalArgumentException e) {
            // expected
        }

        // Empty array leads to ArrayIndexOutOfBoundsException (as per current implementation)
        try {
            MathUtilities.minimum(new BigDecimal[]{});
            fail("Expected ArrayIndexOutOfBoundsException for empty array");
        } catch (ArrayIndexOutOfBoundsException e) {
            // expected
        }
    }
}
