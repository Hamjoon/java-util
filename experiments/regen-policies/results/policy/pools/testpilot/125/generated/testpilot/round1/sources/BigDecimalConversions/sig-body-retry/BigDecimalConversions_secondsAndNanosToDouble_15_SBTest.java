package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;

public class BigDecimalConversions_secondsAndNanosToDouble_15_SBTest {

    @Test
    public void testSecondsAndNanosToDouble() {
        // Zero seconds and zero nanos should yield 0 with the same scale as the method returns (scale 9)
        assertEquals(new BigDecimal("0.000000000"),
                BigDecimalConversions.secondsAndNanosToDouble(0L, 0L));

        // Positive seconds with a fractional nanos component
        assertEquals(new BigDecimal("5.250000000"),
                BigDecimalConversions.secondsAndNanosToDouble(5L, 250_000_000L));

        // Negative seconds combined with positive nanos (e.g., -3 + 0.5 = -2.5)
        assertEquals(new BigDecimal("-2.500000000"),
                BigDecimalConversions.secondsAndNanosToDouble(-3L, 500_000_000L));

        // Large values to ensure no overflow or precision loss
        assertEquals(new BigDecimal("123456789.123456789"),
                BigDecimalConversions.secondsAndNanosToDouble(123456789L, 123_456_789L));
    }
}
