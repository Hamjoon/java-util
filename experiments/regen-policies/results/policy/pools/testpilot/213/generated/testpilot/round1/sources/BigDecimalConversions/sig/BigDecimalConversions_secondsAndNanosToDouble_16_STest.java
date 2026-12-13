package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import org.junit.Test;
import static org.junit.Assert.*;

public class BigDecimalConversions_secondsAndNanosToDouble_16_STest {

    @Test
    public void testSecondsAndNanosToDouble() {
        // 0 seconds, 0 nanos → 0.0
        assertEquals(0.0, BigDecimalConversions.secondsAndNanosToDouble(0L, 0L), 0.0);

        // Simple positive conversion: 5 seconds + 500,000,000 nanos = 5.5 seconds
        assertEquals(5.5, BigDecimalConversions.secondsAndNanosToDouble(5L, 500_000_000L), 1e-12);

        // Simple negative conversion: -3 seconds + -250,000,000 nanos = -3.25 seconds
        assertEquals(-3.25, BigDecimalConversions.secondsAndNanosToDouble(-3L, -250_000_000L), 1e-12);

        // Mixed sign: 2 seconds + -300,000,000 nanos = 1.7 seconds
        assertEquals(1.7, BigDecimalConversions.secondsAndNanosToDouble(2L, -300_000_000L), 1e-12);

        // Edge case: values that would overflow a double → Infinity
        double overflowResult = BigDecimalConversions.secondsAndNanosToDouble(Long.MAX_VALUE, 999_999_999L);
        assertTrue(Double.isInfinite(overflowResult));
    }
}
