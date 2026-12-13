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
        // Normal case – mixed positive, negative and duplicate values
        BigDecimal[] mixed = {
                new BigDecimal("10.5"),
                new BigDecimal("-2.3"),
                new BigDecimal("10.5"),
                new BigDecimal("100")
        };
        BigDecimal result = MathUtilities.maximum(mixed);
        assertEquals(new BigDecimal("100"), result);

        // Single‑element array – should return that element unchanged
        BigDecimal[] single = { new BigDecimal("42") };
        assertEquals(new BigDecimal("42"), MathUtilities.maximum(single));

        // Null entry – should throw IllegalArgumentException with the expected message
        try {
            MathUtilities.maximum(new BigDecimal[]{new BigDecimal("1"), null});
            fail("Expected IllegalArgumentException for null array entry");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("Cannot pass null"));
        }
    }
}
