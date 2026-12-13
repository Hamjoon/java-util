package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;
import java.time.Instant;

public class BigDecimalConversions_toInstant_2_SBTest {

    @Test
    public void testToInstant() {
        // Simple positive value with exact nanosecond fraction
        BigDecimal bd1 = new BigDecimal("1618033988.123456789");
        Instant expected1 = Instant.ofEpochSecond(1_618_033_988L, 123_456_789L);
        Instant actual1 = BigDecimalConversions.toInstant(bd1, null);
        assertEquals("Instant conversion with exact nanoseconds failed", expected1, actual1);

        // Value with more than 9 fractional digits – extra digits should be truncated
        BigDecimal bd2 = new BigDecimal("10.9876543219"); // 10.9876543219 seconds
        Instant expected2 = Instant.ofEpochSecond(10L, 987_654_321L); // nanoseconds truncated to 9 digits
        Instant actual2 = BigDecimalConversions.toInstant(bd2, null);
        assertEquals("Instant conversion should truncate excess nanosecond digits", expected2, actual2);

        // Negative value – ensure sign handling matches BigDecimal.remainder behavior
        BigDecimal bd3 = new BigDecimal("-5.250000001");
        // seconds part is -5, fractional part is -0.250000001, movePointRight(9) => -250_000_001 ns
        // Instant.ofEpochSecond handles negative epoch seconds and nanoseconds correctly
        Instant expected3 = Instant.ofEpochSecond(-5L, -250_000_001L);
        Instant actual3 = BigDecimalConversions.toInstant(bd3, null);
        assertEquals("Instant conversion for negative values failed", expected3, actual3);
    }
}
