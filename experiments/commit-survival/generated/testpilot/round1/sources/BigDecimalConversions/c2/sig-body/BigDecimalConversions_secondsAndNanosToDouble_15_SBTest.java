package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;

public class BigDecimalConversions_secondsAndNanosToDouble_15_SBTest {

    @Test
    public void testSecondsAndNanosToDouble() {
        // 1) Simple positive values
        BigDecimal result1 = BigDecimalConversions.secondsAndNanosToDouble(5L, 250_000_000L);
        assertEquals(new BigDecimal("5.25"), result1);

        // 2) Zero seconds and zero nanos
        BigDecimal result2 = BigDecimalConversions.secondsAndNanosToDouble(0L, 0L);
        assertEquals(BigDecimal.ZERO, result2);

        // 3) Positive seconds with maximum nanos (just under one second)
        BigDecimal result3 = BigDecimalConversions.secondsAndNanosToDouble(2L, 999_999_999L);
        assertEquals(new BigDecimal("2.999999999"), result3);

        // 4) Negative seconds and negative nanos
        BigDecimal result4 = BigDecimalConversions.secondsAndNanosToDouble(-3L, -500_000_000L);
        assertEquals(new BigDecimal("-3.5"), result4);

        // 5) Mixed sign: negative seconds, positive nanos (should subtract nanos)
        BigDecimal result5 = BigDecimalConversions.secondsAndNanosToDouble(-4L, 250_000_000L);
        assertEquals(new BigDecimal("-3.75"), result5);
    }
}
