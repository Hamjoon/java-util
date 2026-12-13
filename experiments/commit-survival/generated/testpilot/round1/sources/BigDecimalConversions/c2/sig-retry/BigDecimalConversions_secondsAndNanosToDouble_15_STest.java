package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.math.BigDecimal;

/**
 * Tests for {@link BigDecimalConversions#secondsAndNanosToDouble(long, long)}.
 *
 * The method now returns a {@link BigDecimal} instead of a primitive {@code double}.
 * The test extracts the {@code double} value for tolerance‑based assertions.
 */
public class BigDecimalConversions_secondsAndNanosToDouble_15_STest {

    @Test
    public void testSecondsAndNanosToDouble() {
        // Simple positive values
        BigDecimal result1 = BigDecimalConversions.secondsAndNanosToDouble(2L, 250_000_000L);
        assertThat(result1.doubleValue(), Matchers.closeTo(2.25, 1e-12));

        // Zero values
        BigDecimal resultZero = BigDecimalConversions.secondsAndNanosToDouble(0L, 0L);
        assertEquals(0.0, resultZero.doubleValue(), 0.0);

        // Large values – verify that the conversion does not lose precision beyond the nanosecond fraction
        long largeSeconds = 123_456_789L;
        long largeNanos   = 987_654_321L; // < 1_000_000_000
        double expectedLarge = largeSeconds + largeNanos / 1_000_000_000.0;
        BigDecimal resultLarge = BigDecimalConversions.secondsAndNanosToDouble(largeSeconds, largeNanos);
        assertThat(resultLarge.doubleValue(), Matchers.closeTo(expectedLarge, 1e-12));

        // Negative seconds (nanos should be treated as positive fraction of a second)
        BigDecimal resultNeg = BigDecimalConversions.secondsAndNanosToDouble(-3L, 750_000_000L);
        // Expected: -3 + 0.75 = -2.25
        assertThat(resultNeg.doubleValue(), Matchers.closeTo(-2.25, 1e-12));
    }
}
