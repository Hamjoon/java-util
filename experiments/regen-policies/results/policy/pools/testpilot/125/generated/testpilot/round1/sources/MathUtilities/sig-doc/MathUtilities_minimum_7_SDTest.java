package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;

import java.math.BigDecimal;

/**
 * Tests for {@link MathUtilities#minimum(BigDecimal...)}.
 */
public class MathUtilities_minimum_7_SDTest {

    @Test
    public void testMinimum() {
        // Arrange: a mixed set of positive, negative and zero values
        BigDecimal[] values = new BigDecimal[] {
                new BigDecimal("5.5"),
                new BigDecimal("-2.3"),
                new BigDecimal("0"),
                new BigDecimal("5.5")
        };

        // Act: compute the minimum
        BigDecimal result = MathUtilities.minimum(values);

        // Assert: the smallest value should be -2.3
        BigDecimal expected = new BigDecimal("-2.3");
        assertEquals("The minimum value returned by MathUtilities.minimum is incorrect.", expected, result);
    }
}
