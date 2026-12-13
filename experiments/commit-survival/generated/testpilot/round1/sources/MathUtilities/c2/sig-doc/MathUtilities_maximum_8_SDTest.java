package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;

public class MathUtilities_maximum_8_SDTest {

    @Test
    public void testMaximum() {
        // Mixed positive, negative and zero values
        BigDecimal[] mixed = {
                new BigDecimal("-10.5"),
                new BigDecimal("0"),
                new BigDecimal("3.14"),
                new BigDecimal("2.718")
        };
        BigDecimal maxMixed = MathUtilities.maximum(mixed);
        assertEquals(new BigDecimal("3.14"), maxMixed);

        // Single‑element array
        BigDecimal[] single = { new BigDecimal("42") };
        BigDecimal maxSingle = MathUtilities.maximum(single);
        assertEquals(new BigDecimal("42"), maxSingle);

        // All equal values
        BigDecimal[] equal = {
                new BigDecimal("5"),
                new BigDecimal("5"),
                new BigDecimal("5")
        };
        BigDecimal maxEqual = MathUtilities.maximum(equal);
        assertEquals(new BigDecimal("5"), maxEqual);
    }
}
