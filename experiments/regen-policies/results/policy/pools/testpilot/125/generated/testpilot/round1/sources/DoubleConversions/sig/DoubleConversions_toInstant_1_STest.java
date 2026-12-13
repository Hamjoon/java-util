package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Instant;

public class DoubleConversions_toInstant_1_STest {

    @Test
    public void testToInstant() {
        // A double representing epoch seconds with fractional nanoseconds
        double epochSeconds = 1622548800.123456789; // 2021-06-01T12:00:00.123456789Z

        // Expected Instant: seconds part + nanos derived from the fractional part
        long secondsPart = 1622548800L;
        long nanosPart = 123456789L; // (0.123456789 * 1_000_000_000)

        Instant expected = Instant.ofEpochSecond(secondsPart, nanosPart);
        Instant actual = DoubleConversions.toInstant(epochSeconds, null);

        assertEquals("Instant conversion from double should match expected value", expected, actual);

        // Verify that a null input returns null (the method is expected to be null‑safe)
        assertNull("Null input should produce null Instant", DoubleConversions.toInstant(null, null));
    }
}
