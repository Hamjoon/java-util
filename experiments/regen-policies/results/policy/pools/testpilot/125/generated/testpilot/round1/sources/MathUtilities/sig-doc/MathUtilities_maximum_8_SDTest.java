package com.cedarsoftware.util;

import com.cedarsoftware.util.MathUtilities;
import org.junit.Test;
import java.math.BigDecimal;
import static org.junit.Assert.*;

public class MathUtilities_maximum_8_SDTest {

    @Test
    public void testMaximum() {
        // Typical mixed values
        BigDecimal[] mixed = {
                new BigDecimal("1.5"),
                new BigDecimal("-2.3"),
                new BigDecimal("10"),
                new BigDecimal("5")
        };
        BigDecimal resultMixed = MathUtilities.maximum(mixed);
        assertEquals(new BigDecimal("10"), resultMixed);

        // Single‑element array – the element itself should be returned
        BigDecimal[] single = { new BigDecimal("-100") };
        BigDecimal resultSingle = MathUtilities.maximum(single);
        assertEquals(new BigDecimal("-100"), resultSingle);
    }
}
