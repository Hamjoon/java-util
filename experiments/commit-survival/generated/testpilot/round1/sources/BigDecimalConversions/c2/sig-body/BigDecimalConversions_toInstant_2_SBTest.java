package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Tests for {@link BigDecimalConversions#toInstant(Object, Converter)}.
 */
public class BigDecimalConversions_toInstant_2_SBTest {

    @Test
    public void testToInstant() {
        // Whole seconds – no fractional part
        BigDecimal whole = new BigDecimal("12345");
        Instant expectedWhole = Instant.ofEpochSecond(12345L, 0L);
        assertThat(BigDecimalConversions.toInstant(whole, null), is(equalTo(expectedWhole)));

        // Positive seconds with fractional nanoseconds
        BigDecimal fractional = new BigDecimal("12345.678901234");
        // 0.678901234 * 1_000_000_000 = 678_901_234 (truncated)
        Instant expectedFractional = Instant.ofEpochSecond(12345L, 678_901_234L);
        assertThat(BigDecimalConversions.toInstant(fractional, null), is(equalTo(expectedFractional)));

        // Fraction that would round up if rounding were applied – method truncates
        BigDecimal roundUp = new BigDecimal("0.0000000019"); // 1.9 nanoseconds
        // movePointRight(9) => 1.9, longValue() => 1 (truncation)
        Instant expectedRoundUp = Instant.ofEpochSecond(0L, 1L);
        assertThat(BigDecimalConversions.toInstant(roundUp, null), is(equalTo(expectedRoundUp)));

        // Negative whole seconds
        BigDecimal negativeWhole = new BigDecimal("-9876");
        Instant expectedNegWhole = Instant.ofEpochSecond(-9876L, 0L);
        assertThat(BigDecimalConversions.toInstant(negativeWhole, null), is(equalTo(expectedNegWhole)));

        // Negative seconds with fractional part
        BigDecimal negativeFractional = new BigDecimal("-9876.123456789");
        // remainder = -0.123456789, movePointRight(9) => -123_456_789
        Instant expectedNegFractional = Instant.ofEpochSecond(-9876L, -123_456_789L);
        assertThat(BigDecimalConversions.toInstant(negativeFractional, null), is(equalTo(expectedNegFractional)));
    }
}
