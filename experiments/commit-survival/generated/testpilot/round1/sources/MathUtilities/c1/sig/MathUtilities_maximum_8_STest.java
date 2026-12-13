package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;

public class MathUtilities_maximum_8_STest {

    @Test
    public void testMaximum() {
        // Normal case: mixed positive, negative and zero values
        BigDecimal[] mixed = {
                new BigDecimal("1.5"),
                new BigDecimal("-2.3"),
                new BigDecimal("0"),
                new BigDecimal("10.0")
        };
        BigDecimal result = MathUtilities.maximum(mixed);
        assertEquals(new BigDecimal("10.0"), result);

        // Single‑element array (or var‑arg) should return that element
        BigDecimal single = new BigDecimal("5.25");
        assertEquals(single, MathUtilities.maximum(single));

        // Null array should result in a NullPointerException (as per typical var‑arg contract)
        try {
            MathUtilities.maximum((BigDecimal[]) null);
            fail("Expected NullPointerException when passing a null array");
        } catch (NullPointerException expected) {
            // expected – test passes
        }
    }
}
