package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;

public class MathUtilities_minimum_7_SDUTest {

    @Test
    public void testMinimum() {
        // Normal case: array with several values
        BigDecimal[] values = {
                new BigDecimal("10.5"),
                new BigDecimal("-2.3"),
                new BigDecimal("0"),
                new BigDecimal("7.8")
        };
        BigDecimal result = MathUtilities.minimum(values);
        assertEquals("The minimum value should be -2.3", new BigDecimal("-2.3"), result);

        // Null array argument should throw IllegalArgumentException
        try {
            MathUtilities.minimum((BigDecimal[]) null);
            fail("Expected IllegalArgumentException for null array argument");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }

        // Array containing a null element should also throw IllegalArgumentException
        BigDecimal[] withNull = { new BigDecimal("1.0"), null, new BigDecimal("2.0") };
        try {
            MathUtilities.minimum(withNull);
            fail("Expected IllegalArgumentException for array containing null element");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
