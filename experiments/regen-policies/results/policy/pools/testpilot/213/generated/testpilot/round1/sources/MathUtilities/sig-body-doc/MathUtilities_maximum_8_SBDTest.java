package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.math.BigDecimal;

public class MathUtilities_maximum_8_SBDTest {

    @Test
    public void testMaximum() {
        // Normal case with several values, including duplicates
        BigDecimal[] values = {
                new BigDecimal("1.5"),
                new BigDecimal("3.2"),
                new BigDecimal("-2"),
                new BigDecimal("3.2")
        };
        BigDecimal result = MathUtilities.maximum(values);
        assertEquals(new BigDecimal("3.2"), result);

        // Single‑element array should return that element unchanged
        BigDecimal[] single = { new BigDecimal("5") };
        assertEquals(new BigDecimal("5"), MathUtilities.maximum(single));

        // Array containing a null entry must throw IllegalArgumentException
        BigDecimal[] withNull = { new BigDecimal("1"), null };
        try {
            MathUtilities.maximum(withNull);
            fail("Expected IllegalArgumentException when a null entry is present");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("Cannot pass null BigDecimal entry"));
        }
    }
}
