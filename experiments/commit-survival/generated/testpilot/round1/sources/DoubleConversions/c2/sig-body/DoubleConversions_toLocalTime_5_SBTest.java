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

        // Normal conversion: 12.3456789 seconds -> 00:00:12.345678900
        double seconds = 12.3456789;
        LocalTime expected = LocalTime.ofNanoOfDay((long) (seconds * 1_000_000_000L));
        LocalTime actual = DoubleConversions.toLocalTime(seconds, null);
        assertEquals(expected, actual);

        // Edge conversion: maximum allowed seconds (just under 24h)
        double maxSeconds = 86_399.999_999_999; // 23:59:59.999999999
        LocalTime maxExpected = LocalTime.ofNanoOfDay((long) (maxSeconds * 1_000_000_000L));
        LocalTime maxActual = DoubleConversions.toLocalTime(maxSeconds, null);
        assertEquals(maxExpected, maxActual);

        // Invalid conversion: negative seconds should throw IllegalArgumentException
        double negative = -0.1;
        try {
            DoubleConversions.toLocalTime(negative, null);
            fail("Expected IllegalArgumentException for negative input");
        } catch (IllegalArgumentException e) {
            String expectedMessage = "Input value [" + negative + "] for conversion to LocalTime must be >= 0 && <= 86399.999999999";
            assertEquals(expectedMessage, e.getMessage());
        }

        // Invalid conversion: seconds greater than max should also throw IllegalArgumentException
        double tooLarge = 86_400.0; // exactly 24 hours, out of range
        try {
            DoubleConversions.toLocalTime(tooLarge, null);
            fail("Expected IllegalArgumentException for out‑of‑range input");
        } catch (IllegalArgumentException e) {
            String expectedMessage = "Input value [" + tooLarge + "] for conversion to LocalTime must be >= 0 && <= 86399.999999999";
            assertEquals(expectedMessage, e.getMessage());
        }
    }
}
