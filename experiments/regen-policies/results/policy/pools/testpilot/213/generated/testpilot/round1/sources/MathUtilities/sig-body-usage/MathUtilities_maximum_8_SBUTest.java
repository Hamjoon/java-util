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
        // Normal case with mixed values
        BigDecimal[] mixed = {
                new BigDecimal("1.5"),
                new BigDecimal("2.0"),
                new BigDecimal("0.5")
        };
        assertEquals(new BigDecimal("2.0"), MathUtilities.maximum(mixed));

        // All negative values – the “largest” is the one closest to zero
        BigDecimal[] negatives = {
                new BigDecimal("-10"),
                new BigDecimal("-5"),
                new BigDecimal("-20")
        };
        assertEquals(new BigDecimal("-5"), MathUtilities.maximum(negatives));

        // Single element array – should return that element unchanged
        BigDecimal[] single = { new BigDecimal("42") };
        assertEquals(new BigDecimal("42"), MathUtilities.maximum(single));

        // Null entry among values – should throw IllegalArgumentException
        try {
            MathUtilities.maximum(new BigDecimal("1"), null, new BigDecimal("2"));
            fail("Expected IllegalArgumentException for null BigDecimal entry");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("null BigDecimal"));
        }

        // Single null argument – also should throw IllegalArgumentException
        try {
            MathUtilities.maximum((BigDecimal) null);
            fail("Expected IllegalArgumentException for single null BigDecimal");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("null BigDecimal"));
        }
    }
}
