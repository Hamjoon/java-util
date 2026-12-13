package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;

public class BigDecimalConversions_secondsAndNanosToDouble_15_SBTest {

    @Test
    public void testSecondsAndNanosToDouble() {
        // 1. Simple positive seconds and nanos
        long seconds1 = 12L;
        long nanos1 = 345_678_901L; // 0.345678901 seconds
        BigDecimal expected1 = BigDecimal.valueOf(seconds1).add(BigDecimal.valueOf(nanos1, 9));
        BigDecimal actual1 = BigDecimalConversions.secondsAndNanosToDouble(seconds1, nanos1);
        assertEquals("Positive seconds + nanos", expected1, actual1);

        // 2. Zero seconds, positive nanos
        long seconds2 = 0L;
        long nanos2 = 500_000_000L; // half a second
        BigDecimal expected2 = BigDecimal.valueOf(seconds2).add(BigDecimal.valueOf(nanos2, 9));
        BigDecimal actual2 = BigDecimalConversions.secondsAndNanosToDouble(seconds2, nanos2);
        assertEquals("Zero seconds, positive nanos", expected2, actual2);

        // 3. Negative seconds, positive nanos (should still add nanos)
        long seconds3 = -7L;
        long nanos3 = 250_000_000L; // 0.25 seconds
        BigDecimal expected3 = BigDecimal.valueOf(seconds3).add(BigDecimal.valueOf(nanos3, 9));
        BigDecimal actual3 = BigDecimalConversions.secondsAndNanosToDouble(seconds3, nanos3);
        assertEquals("Negative seconds, positive nanos", expected3, actual3);

        // 4. Positive seconds, negative nanos (represents subtraction of fraction)
        long seconds4 = 3L;
        long nanos4 = -125_000_000L; // -0.125 seconds
        BigDecimal expected4 = BigDecimal.valueOf(seconds4).add(BigDecimal.valueOf(nanos4, 9));
        BigDecimal actual4 = BigDecimalConversions.secondsAndNanosToDouble(seconds4, nanos4);
        assertEquals("Positive seconds, negative nanos", expected4, actual4);

        // 5. Large values to ensure no overflow in BigDecimal construction
        long seconds5 = Long.MAX_VALUE / 2;
        long nanos5 = 999_999_999L;
        BigDecimal expected5 = BigDecimal.valueOf(seconds5).add(BigDecimal.valueOf(nanos5, 9));
        BigDecimal actual5 = BigDecimalConversions.secondsAndNanosToDouble(seconds5, nanos5);
        assertEquals("Large seconds with max nanos", expected5, actual5);
    }
}
