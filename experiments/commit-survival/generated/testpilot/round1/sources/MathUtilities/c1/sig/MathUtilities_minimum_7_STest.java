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
                new BigDecimal("0"),
                new BigDecimal("10")
        };
        assertEquals(new BigDecimal("-2.3"), MathUtilities.minimum(mixed));

        // Array containing null elements – nulls should be ignored
        BigDecimal[] withNulls = {
                null,
                new BigDecimal("3"),
                new BigDecimal("-1"),
                null
        };
        assertEquals(new BigDecimal("-1"), MathUtilities.minimum(withNulls));

        // All elements are null – should return null
        BigDecimal[] allNull = { null, null };
        assertNull(MathUtilities.minimum(allNull));

        // Empty array – should return null
        assertNull(MathUtilities.minimum(new BigDecimal[] {}));

        // Single‑element array – should return that element
        BigDecimal[] single = { new BigDecimal("42") };
        assertEquals(new BigDecimal("42"), MathUtilities.minimum(single));
    }
}
