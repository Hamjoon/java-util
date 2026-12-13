package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.convert.DoubleConversions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Instant;

public class DoubleConversions_toInstant_1_STest {

    @Test
    public void testToInstant() {
        // A double representing epoch seconds with fractional nanoseconds
        double epochSeconds = 1622548800.123456789; // 2021-06-01T12:00:00.123456789Z (approx)

        // Compute the expected Instant using the same conversion logic that DoubleConversions.toInstant uses.
        long secondsPart = (long) epochSeconds;
        long nanosPart = (long) ((epochSeconds - secondsPart) * 1_000_000_000d);

        Instant expected = Instant.ofEpochSecond(secondsPart, nanosPart);
        Instant actual = DoubleConversions.toInstant(epochSeconds, null);

        assertEquals("Instant conversion from double should match expected value", expected, actual);

        // Verify that a null input returns null (the method is expected to be null‑safe)
        assertNull("Null input should produce null Instant", DoubleConversions.toInstant(null, null));
    }
}
