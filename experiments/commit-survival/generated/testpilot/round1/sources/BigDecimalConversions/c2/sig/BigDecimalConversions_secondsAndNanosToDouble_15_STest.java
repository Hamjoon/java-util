package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link BigDecimalConversions#secondsAndNanosToDouble(long, long)}.
 */
public class BigDecimalConversions_secondsAndNanosToDouble_15_STest {

    @Test
    public void testSecondsAndNanosToDouble() {
        // Simple positive values
        double result1 = BigDecimalConversions.secondsAndNanosToDouble(2L, 250_000_000L);
        assertThat(result1, Matchers.closeTo(2.25, 1e-12));

        // Zero values
        double resultZero = BigDecimalConversions.secondsAndNanosToDouble(0L, 0L);
        assertEquals(0.0, resultZero, 0.0);

        // Large values – verify that the conversion does not lose precision beyond the nanosecond fraction
        long largeSeconds = 123_456_789L;
        long largeNanos   = 987_654_321L; // < 1_000_000_000
        double expectedLarge = largeSeconds + largeNanos / 1_000_000_000.0;
        double resultLarge = BigDecimalConversions.secondsAndNanosToDouble(largeSeconds, largeNanos);
        assertThat(resultLarge, Matchers.closeTo(expectedLarge, 1e-12));

        // Negative seconds (nanos should be treated as positive fraction of a second)
        double resultNeg = BigDecimalConversions.secondsAndNanosToDouble(-3L, 750_000_000L);
        // Expected: -3 + 0.75 = -2.25
        assertThat(resultNeg, Matchers.closeTo(-2.25, 1e-12));
    }
}
