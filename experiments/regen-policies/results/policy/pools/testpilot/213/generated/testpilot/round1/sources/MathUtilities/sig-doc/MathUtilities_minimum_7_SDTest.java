package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;

/**
 * Tests for {@link MathUtilities#minimum(BigDecimal[])}.
 */
public class MathUtilities_minimum_7_SDTest {

    @Test
    public void testMinimum() {
        // Normal case – mixed positive, negative and zero values.
        BigDecimal[] values = {
                new BigDecimal("5.5"),
                new BigDecimal("-2.3"),
                new BigDecimal("0"),
                new BigDecimal("5.5")
        };
        BigDecimal min = MathUtilities.minimum(values);
        assertEquals(new BigDecimal("-2.3"), min);

        // Edge case – passing a null array should result in an exception.
        try {
            MathUtilities.minimum((BigDecimal[]) null);
            fail("Expected an exception when the input array is null");
        } catch (NullPointerException | IllegalArgumentException e) {
            // Expected path – the method should guard against null input.
        }
    }
}
