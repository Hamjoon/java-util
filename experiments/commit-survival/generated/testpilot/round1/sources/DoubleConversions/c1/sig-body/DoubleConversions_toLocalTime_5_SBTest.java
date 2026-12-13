package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.LocalTime;

public class DoubleConversions_toLocalTime_5_SBTest {

    @Test
    public void testToLocalTime() {
        // Normal conversion: 0 seconds -> 00:00
        LocalTime ltMidnight = DoubleConversions.toLocalTime(0.0, null);
        assertEquals(LocalTime.MIDNIGHT, ltMidnight);

        // Normal conversion: 1.5 seconds -> 00:00:01.500
        LocalTime ltOneAndHalf = DoubleConversions.toLocalTime(1.5, null);
        LocalTime expected = LocalTime.of(0, 0, 1, 500_000_000);
        assertEquals(expected, ltOneAndHalf);

        // Edge case: maximum valid value just below 24h (86399.999999999 seconds)
        double maxValid = 86_399.999_999_999;
        LocalTime ltMax = DoubleConversions.toLocalTime(maxValid, null);
        assertEquals(LocalTime.ofNanoOfDay((long) (maxValid * 1_000_000_000.0)), ltMax);

        // Out‑of‑range value should throw IllegalArgumentException
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> {
            DoubleConversions.toLocalTime(86_400.0, null); // exactly 24 hours, invalid
        });
        assertTrue(ex.getMessage().contains("must be >= 0 && <= 86399.999999999"));
    }
}
