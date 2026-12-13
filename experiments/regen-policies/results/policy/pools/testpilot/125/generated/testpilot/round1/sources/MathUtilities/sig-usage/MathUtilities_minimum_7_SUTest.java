package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;

public class MathUtilities_minimum_7_SUTest {

    @Test
    public void testMinimum() {
        // Normal case: multiple values
        BigDecimal v1 = new BigDecimal("5.5");
        BigDecimal v2 = new BigDecimal("2.2");
        BigDecimal v3 = new BigDecimal("9.9");
        BigDecimal result = MathUtilities.minimum(v1, v2, v3);
        assertEquals("Minimum of [5.5, 2.2, 9.9] should be 2.2", v2, result);

        // Single element case
        BigDecimal single = new BigDecimal("123.456");
        assertEquals("Minimum of a single element should be the element itself", single,
                MathUtilities.minimum(single));

        // Null argument should throw IllegalArgumentException
        try {
            MathUtilities.minimum((BigDecimal) null);
            fail("Expected IllegalArgumentException when passing a null BigDecimal");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }

        // Null element inside var‑args should also throw IllegalArgumentException
        try {
            MathUtilities.minimum(v1, null, v3);
            fail("Expected IllegalArgumentException when a null element is present in var‑args");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
