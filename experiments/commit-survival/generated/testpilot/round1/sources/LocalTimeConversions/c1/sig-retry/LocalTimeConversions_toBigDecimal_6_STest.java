package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.Converter;
import com.cedarsoftware.util.convert.LocalTimeConversions;
import org.junit.Test;

import java.math.BigDecimal;
import java.time.LocalTime;

import static org.junit.Assert.*;

public class LocalTimeConversions_toBigDecimal_6_STest {

    @Test
    public void testToBigDecimalPositive() {
        // Positive case: LocalTime should be converted to a BigDecimal representing seconds since midnight
        LocalTime time = LocalTime.of(12, 34, 56, 789_000_000); // 12:34:56.789
        // Expected seconds: 12*3600 + 34*60 + 56 = 45296, plus 0.789 seconds from nanoseconds
        BigDecimal expected = new BigDecimal("45296.789");
        BigDecimal actual = LocalTimeConversions.toBigDecimal(time, (Converter) null);
        // Use compareTo to avoid scale differences
        assertEquals("BigDecimal conversion from LocalTime is incorrect", 0, expected.compareTo(actual));
    }

    @Test(expected = ClassCastException.class)
    public void testToBigDecimalNegative() {
        // Negative case: non‑LocalTime input should cause a ClassCastException (current implementation behavior)
        Object notATime = "2021-01-01T00:00:00";
        LocalTimeConversions.toBigDecimal(notATime, (Converter) null);
    }
}
