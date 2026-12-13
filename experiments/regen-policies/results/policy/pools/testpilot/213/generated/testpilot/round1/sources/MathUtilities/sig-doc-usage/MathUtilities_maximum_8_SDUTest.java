package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;

public class MathUtilities_maximum_8_SDUTest {

    @Test
    public void testMaximum() {
        // Typical case with several values
        BigDecimal[] values = {
                new BigDecimal("1.23"),
                new BigDecimal("4.56"),
                new BigDecimal("-2.00"),
                new BigDecimal("3.99")
        };
        BigDecimal max = MathUtilities.maximum(values);
        assertEquals(new BigDecimal("4.56"), max);

        // Single‑element array should return that element
        BigDecimal[] single = { new BigDecimal("-10.5") };
        assertEquals(new BigDecimal("-10.5"), MathUtilities.maximum(single));

        // Passing a null array should result in a NullPointerException
        try {
            MathUtilities.maximum((BigDecimal[]) null);
            fail("Expected NullPointerException when passing null array");
        } catch (NullPointerException expected) {
            // expected exception – test passes
        }
    }
}
