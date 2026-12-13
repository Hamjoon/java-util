package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import org.junit.Test;
import java.math.BigDecimal;
import java.time.Duration;
import static org.junit.Assert.*;

public class BigDecimalConversions_toDuration_3_SBTest {

    @Test
    public void testToDuration() {
        // Normal case: whole seconds + fractional part with exactly 9 digits
        BigDecimal bd1 = new BigDecimal("123.456789012");
        Duration result1 = BigDecimalConversions.toDuration(bd1, null);
        Duration expected1 = Duration.ofSeconds(123, 456_789_012L);
        assertEquals("Duration should match whole seconds and nanoseconds", expected1, result1);

        // Truncation case: more than 9 fractional digits – extra digits are dropped
        BigDecimal bd2 = new BigDecimal("1.1234567899");
        Duration result2 = BigDecimalConversions.toDuration(bd2, null);
        Duration expected2 = Duration.ofSeconds(1, 123_456_789L); // .9 nanosecond is truncated
        assertEquals("Duration should truncate nanoseconds beyond 9 digits", expected2, result2);

        // Zero case
        BigDecimal bd3 = BigDecimal.ZERO;
        Duration result3 = BigDecimalConversions.toDuration(bd3, null);
        assertEquals("Zero BigDecimal should produce Duration.ZERO", Duration.ZERO, result3);
    }
}
