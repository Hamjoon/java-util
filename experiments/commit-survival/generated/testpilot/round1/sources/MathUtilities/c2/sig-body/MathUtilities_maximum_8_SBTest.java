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
        // Multiple values – verify the greatest value is returned
        BigDecimal[] many = {
                new BigDecimal("1.5"),
                new BigDecimal("3.2"),
                new BigDecimal("-2.0"),
                new BigDecimal("3.2") // duplicate max to ensure proper handling
        };
        BigDecimal maxMany = MathUtilities.maximum(many);
        assertEquals(new BigDecimal("3.2"), maxMany);

        // Single non‑null value – should return the same instance/value
        BigDecimal single = new BigDecimal("42");
        assertEquals(single, MathUtilities.maximum(single));

        // Null entry – should throw IllegalArgumentException with the expected message
        try {
            MathUtilities.maximum(new BigDecimal("1"), null, new BigDecimal("2"));
            fail("Expected IllegalArgumentException when a null BigDecimal is supplied");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("Cannot pass null BigDecimal entry"));
        }

        // Empty array – the implementation will attempt to access values[0] and throw
        // an ArrayIndexOutOfBoundsException; we verify that this exception occurs.
        try {
            MathUtilities.maximum(new BigDecimal[0]);
            fail("Expected ArrayIndexOutOfBoundsException for empty input array");
        } catch (ArrayIndexOutOfBoundsException e) {
            // Expected path – no further assertions needed
        }
    }
}
