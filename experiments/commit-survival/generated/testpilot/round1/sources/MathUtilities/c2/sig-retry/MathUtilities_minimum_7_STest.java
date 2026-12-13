package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;

public class MathUtilities_minimum_7_STest {

    @Test
    public void testMinimum() {
        // Normal case with mixed positive, negative and zero values
        BigDecimal[] mixed = {
                new BigDecimal("5.5"),
                new BigDecimal("-2.3"),
                new BigDecimal("0")
        };
        assertEquals(new BigDecimal("-2.3"), MathUtilities.minimum(mixed));

        // Single element array – should return that element
        BigDecimal[] single = { new BigDecimal("42") };
        assertEquals(new BigDecimal("42"), MathUtilities.minimum(single));

        // Duplicate values – minimum should be the duplicated value
        BigDecimal[] duplicate = { new BigDecimal("1.0"), new BigDecimal("1.0") };
        assertEquals(new BigDecimal("1.0"), MathUtilities.minimum(duplicate));

        // Null array – should throw IllegalArgumentException
        try {
            MathUtilities.minimum((BigDecimal[]) null);
            fail("Expected IllegalArgumentException when passing a null array");
        } catch (IllegalArgumentException ignored) {
            // expected
        }

        // Array containing a null element – should also throw IllegalArgumentException
        BigDecimal[] withNull = { new BigDecimal("3"), null };
        try {
            MathUtilities.minimum(withNull);
            fail("Expected IllegalArgumentException when array contains a null element");
        } catch (IllegalArgumentException ignored) {
            // expected
        }
    }
}
