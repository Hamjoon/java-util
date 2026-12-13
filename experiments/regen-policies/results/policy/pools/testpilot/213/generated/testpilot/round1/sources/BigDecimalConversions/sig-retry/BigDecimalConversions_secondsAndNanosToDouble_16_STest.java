package com.cedarsoftware.util.convert;

import java.math.BigDecimal;
import org.junit.Test;
import static org.junit.Assert.*;

public class BigDecimalConversions_secondsAndNanosToDouble_16_STest {

    @Test
    public void testSecondsAndNanosToDouble() {
        // 0 seconds, 0 nanos → 0.0
        BigDecimal result0 = BigDecimalConversions.secondsAndNanosToDouble(0L, 0L);
        assertEquals(0.0, result0.doubleValue(), 0.0);

        // Simple positive conversion: 5 seconds + 500,000,000 nanos = 5.5 seconds
        BigDecimal resultPos = BigDecimalConversions.secondsAndNanosToDouble(5L, 500_000_000L);
        assertEquals(5.5, resultPos.doubleValue(), 1e-12);

        // Simple negative conversion: -3 seconds + -250,000,000 nanos = -3.25 seconds
        BigDecimal resultNeg = BigDecimalConversions.secondsAndNanosToDouble(-3L, -250_000_000L);
        assertEquals(-3.25, resultNeg.doubleValue(), 1e-12);

        // Mixed sign: 2 seconds + -300,000,000 nanos = 1.7 seconds
        BigDecimal resultMixed = BigDecimalConversions.secondsAndNanosToDouble(2L, -300_000_000L);
        assertEquals(1.7, resultMixed.doubleValue(), 1e-12);

        // Edge case: values that would overflow a double → Infinity
        BigDecimal overflowResult = BigDecimalConversions.secondsAndNanosToDouble(Long.MAX_VALUE, 999_999_999L);
        assertTrue(Double.isInfinite(overflowResult.doubleValue()));
    }
}
