package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;

// Use this package and copy the imports your test needs.
// (Additional imports from the original stub are retained but not required for this test.)

public class MathUtilities_minimum_7_SUTest {

    @Test
    public void testMinimum() {
        // Normal case: mixed positive, negative and zero values
        BigDecimal[] mixed = {
                new BigDecimal("10.5"),
                new BigDecimal("-2.3"),
                new BigDecimal("0"),
                new BigDecimal("5")
        };
        BigDecimal result = MathUtilities.minimum(mixed);
        assertEquals(new BigDecimal("-2.3"), result);

        // Single‑element array should return that element
        BigDecimal[] single = { new BigDecimal("42") };
        assertEquals(new BigDecimal("42"), MathUtilities.minimum(single));

        // Null array argument must throw IllegalArgumentException
        try {
            MathUtilities.minimum((BigDecimal[]) null);
            fail("Expected IllegalArgumentException for null input array");
        } catch (IllegalArgumentException expected) {
            // expected path
        }

        // Array containing a null element must also throw IllegalArgumentException
        BigDecimal[] withNull = { new BigDecimal("1"), null, new BigDecimal("2") };
        try {
            MathUtilities.minimum(withNull);
            fail("Expected IllegalArgumentException for array containing null element");
        } catch (IllegalArgumentException expected) {
            // expected path
        }
    }
}
