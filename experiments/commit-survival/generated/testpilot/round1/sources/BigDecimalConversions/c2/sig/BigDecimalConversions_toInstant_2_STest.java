package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.math.BigDecimal;
import java.time.Instant;
import org.mockito.Mockito;

/**
 * Tests for {@link BigDecimalConversions#toInstant(Object, Converter)}.
 */
public class BigDecimalConversions_toInstant_2_STest {

    @Test
    public void testToInstant() {
        // Arrange
        Converter converter = Mockito.mock(Converter.class);

        // 1. Typical positive value with fractional nanoseconds
        BigDecimal bdPositive = new BigDecimal("1622547801.123456789");
        Instant expectedPositive = Instant.ofEpochSecond(1622547801L, 123456789L);
        Instant actualPositive = BigDecimalConversions.toInstant(bdPositive, converter);
        assertEquals("Positive value conversion failed", expectedPositive, actualPositive);

        // 2. Zero value (no fractional part)
        BigDecimal bdZero = new BigDecimal("0");
        Instant expectedZero = Instant.ofEpochSecond(0L, 0L);
        Instant actualZero = BigDecimalConversions.toInstant(bdZero, converter);
        assertEquals("Zero value conversion failed", expectedZero, actualZero);

        // 3. Negative value with fractional part
        // -1.5 seconds should be represented as -2 seconds + 500_000_000 nanos
        BigDecimal bdNegative = new BigDecimal("-1.5");
        Instant expectedNegative = Instant.ofEpochSecond(-2L, 500_000_000L);
        Instant actualNegative = BigDecimalConversions.toInstant(bdNegative, converter);
        assertEquals("Negative value conversion failed", expectedNegative, actualNegative);
    }
}
