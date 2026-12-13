package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.math.BigDecimal;
import java.time.Duration;

/**
 * Tests for {@link BigDecimalConversions#toDuration(Object, Converter)}.
 */
public class BigDecimalConversions_toDuration_3_STest {

    @Test
    public void testToDuration() {
        // Arrange – a mock Converter (the method does not use it, but the signature requires it)
        Converter mockConverter = Mockito.mock(Converter.class);

        // 1. Whole‑number BigDecimal → exact seconds
        BigDecimal whole = new BigDecimal("10");
        Duration expectedWhole = Duration.ofSeconds(10);
        Duration actualWhole = BigDecimalConversions.toDuration(whole, mockConverter);
        assertEquals("Duration for whole‑number BigDecimal is incorrect", expectedWhole, actualWhole);

        // 2. Fractional BigDecimal → seconds + nanos
        BigDecimal fractional = new BigDecimal("5.75"); // 5 seconds + 0.75 s = 750 000 000 ns
        Duration expectedFractional = Duration.ofSeconds(5, 750_000_000);
        Duration actualFractional = BigDecimalConversions.toDuration(fractional, mockConverter);
        assertEquals("Duration for fractional BigDecimal is incorrect", expectedFractional, actualFractional);

        // 3. Negative fractional BigDecimal → negative seconds and nanos
        BigDecimal negative = new BigDecimal("-2.5"); // –2.5 s = –3 s + 500 000 000 ns (normalized)
        Duration expectedNegative = Duration.ofSeconds(-3).plusNanos(500_000_000);
        Duration actualNegative = BigDecimalConversions.toDuration(negative, mockConverter);
        assertEquals("Duration for negative fractional BigDecimal is incorrect", expectedNegative, actualNegative);

        // 4. Null input should return null (the implementation follows the usual conversion contract)
        Duration actualNull = BigDecimalConversions.toDuration(null, mockConverter);
        assertNull("Duration conversion of null should be null", actualNull);
    }
}
