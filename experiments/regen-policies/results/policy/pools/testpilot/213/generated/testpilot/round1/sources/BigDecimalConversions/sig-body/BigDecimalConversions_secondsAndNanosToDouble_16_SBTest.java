package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import org.junit.Test;
import java.math.BigDecimal;
import static org.junit.Assert.*;

public class BigDecimalConversions_secondsAndNanosToDouble_16_SBTest {

    @Test
    public void testSecondsAndNanosToDouble() {
        // 0 seconds, 0 nanos -> 0.000000000 (scale 9)
        BigDecimal actual = BigDecimalConversions.secondsAndNanosToDouble(0L, 0L);
        BigDecimal expected = new BigDecimal("0.000000000");
        assertEquals("Zero seconds and nanos", 0, actual.compareTo(expected));

        // Positive values
        actual = BigDecimalConversions.secondsAndNanosToDouble(123L, 456_789_012L);
        expected = new BigDecimal("123.456789012");
        assertEquals("Positive seconds and nanos", 0, actual.compareTo(expected));

        // Negative seconds and nanos
        actual = BigDecimalConversions.secondsAndNanosToDouble(-5L, -1L);
        expected = new BigDecimal("-5.000000001");
        assertEquals("Negative seconds and nanos", 0, actual.compareTo(expected));

        // Nanos larger than 1_000_000_000 (should simply add)
        actual = BigDecimalConversions.secondsAndNanosToDouble(2L, 1_200_000_000L);
        expected = new BigDecimal("3.200000000");
        assertEquals("Nanos exceeding one second", 0, actual.compareTo(expected));
    }
}
