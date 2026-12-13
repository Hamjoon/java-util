package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;

/**
 * Tests for {@link MathUtilities#minimum(BigDecimal...)}.
 */
public class MathUtilities_minimum_7_SDUTest {

    @Test
    public void testMinimum() {
        // Normal case – mixed positive, negative and zero values
        BigDecimal[] values = {
                new BigDecimal("10.5"),
                new BigDecimal("-2.3"),
                BigDecimal.ZERO,
                new BigDecimal("3.14")
        };
        BigDecimal result = MathUtilities.minimum(values);
        assertEquals("The minimum value should be -2.3", new BigDecimal("-2.3"), result);

        // Null array – should throw IllegalArgumentException
        try {
            MathUtilities.minimum((BigDecimal[]) null);
            fail("Expected IllegalArgumentException for null array");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }

        // Array containing a null element – should also throw IllegalArgumentException
        try {
            MathUtilities.minimum(new BigDecimal[]{BigDecimal.ONE, null, new BigDecimal("5")});
            fail("Expected IllegalArgumentException for array containing null element");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
