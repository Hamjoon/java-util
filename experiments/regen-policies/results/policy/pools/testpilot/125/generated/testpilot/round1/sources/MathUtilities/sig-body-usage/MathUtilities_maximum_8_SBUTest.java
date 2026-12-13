package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.math.BigDecimal;

public class MathUtilities_maximum_8_SBUTest {

    @Test
    public void testMaximum() {
        // 1. Single element – should return the same instance
        BigDecimal single = new BigDecimal("5.5");
        assertSame("Maximum of a single element should be the element itself",
                single, MathUtilities.maximum(single));

        // 2. Multiple elements – should return the greatest value
        BigDecimal[] many = {
                new BigDecimal("-2.0"),
                new BigDecimal("1.2"),
                new BigDecimal("3.4"),
                new BigDecimal("3.4")   // duplicate max to test tie handling
        };
        BigDecimal expectedMax = new BigDecimal("3.4");
        assertEquals("Maximum of several values should be the greatest one",
                expectedMax, MathUtilities.maximum(many));

        // 3. Null entry – should throw IllegalArgumentException
        try {
            MathUtilities.maximum(new BigDecimal("1"), null, new BigDecimal("2"));
            fail("Expected IllegalArgumentException when a null BigDecimal is supplied");
        } catch (IllegalArgumentException e) {
            assertThat("Exception message should mention null entry",
                    e.getMessage(), Matchers.containsString("null BigDecimal"));
        }
    }
}
