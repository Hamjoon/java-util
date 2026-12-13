package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.time.LocalTime;

public class DoubleConversions_toLocalTime_5_SBTest {

    @Test
    public void testToLocalTime() {
        // Valid conversions
        assertEquals(LocalTime.MIDNIGHT,
                DoubleConversions.toLocalTime(0.0, null));

        assertEquals(LocalTime.of(0, 0, 1, 500_000_000),
                DoubleConversions.toLocalTime(1.5, null));

        assertEquals(LocalTime.of(23, 59, 59, 999_999_999),
                DoubleConversions.toLocalTime(86399.999999999, null));

        // Invalid conversion – negative seconds
        try {
            DoubleConversions.toLocalTime(-1.0, null);
            fail("Expected IllegalArgumentException for negative seconds");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("must be >= 0 && <= 86399.999999999"));
        }

        // Invalid conversion – seconds greater than a day
        try {
            DoubleConversions.toLocalTime(86400.0, null);
            fail("Expected IllegalArgumentException for seconds > 24h");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("must be >= 0 && <= 86399.999999999"));
        }
    }
}
