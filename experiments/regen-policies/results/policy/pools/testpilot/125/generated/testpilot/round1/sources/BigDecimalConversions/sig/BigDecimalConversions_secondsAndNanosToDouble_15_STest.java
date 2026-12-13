package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.BigDecimalConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class BigDecimalConversions_secondsAndNanosToDouble_15_STest {

    @Test
    public void testSecondsAndNanosToDouble() {
        // Simple whole seconds
        assertThat(BigDecimalConversions.secondsAndNanosToDouble(0L, 0L), closeTo(0.0, 1e-12));
        assertThat(BigDecimalConversions.secondsAndNanosToDouble(5L, 0L), closeTo(5.0, 1e-12));
        assertThat(BigDecimalConversions.secondsAndNanosToDouble(-3L, 0L), closeTo(-3.0, 1e-12));

        // Seconds with nanoseconds fraction
        assertThat(BigDecimalConversions.secondsAndNanosToDouble(2L, 500_000_000L), closeTo(2.5, 1e-12));
        assertThat(BigDecimalConversions.secondsAndNanosToDouble(-2L, 250_000_000L), closeTo(-1.75, 1e-12));
        assertThat(BigDecimalConversions.secondsAndNanosToDouble(0L, 1_000_000L), closeTo(0.001, 1e-12));

        // Edge values: max long seconds with zero nanos
        long maxSec = Long.MAX_VALUE;
        assertThat(BigDecimalConversions.secondsAndNanosToDouble(maxSec, 0L), closeTo((double) maxSec, 1e-6));

        // Edge values: min long seconds with zero nanos
        long minSec = Long.MIN_VALUE;
        assertThat(BigDecimalConversions.secondsAndNanosToDouble(minSec, 0L), closeTo((double) minSec, 1e-6));

        // Nanos exceeding one second should be treated as fraction only (method contract assumes 0 <= nanos < 1_000_000_000)
        // Here we verify that providing such a value still yields a mathematically correct result.
        assertThat(BigDecimalConversions.secondsAndNanosToDouble(1L, 1_500_000_000L), closeTo(2.5, 1e-12));
    }
}
