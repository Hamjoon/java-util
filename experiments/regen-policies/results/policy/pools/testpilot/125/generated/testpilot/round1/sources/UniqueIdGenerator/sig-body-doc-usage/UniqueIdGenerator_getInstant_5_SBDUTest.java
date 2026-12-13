package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Instant;

public class UniqueIdGenerator_getInstant_5_SBDUTest {

    @Test
    public void testGetInstant() {
        // ---- Test normal behavior ----
        // Choose a known epoch millisecond value
        long epochMilli = 1_632_548_800_123L; // corresponds to 2021-09-01T00:00:00.123Z
        // Construct a uniqueId that will decode to the above epochMilli.
        // The getInstant method divides the id by 100_000, so we multiply back.
        long uniqueId = epochMilli * 100_000L; // remainder bits are zero
        Instant expected = Instant.ofEpochMilli(epochMilli);
        Instant actual = UniqueIdGenerator.getInstant(uniqueId);
        assertEquals("Instant extracted from uniqueId does not match expected value", expected, actual);

        // ---- Test error handling for negative IDs ----
        long negativeId = -1L;
        try {
            UniqueIdGenerator.getInstant(negativeId);
            fail("Expected IllegalArgumentException for negative uniqueId");
        } catch (IllegalArgumentException e) {
            // Expected exception; verify message contains hint about positivity
            assertTrue("Exception message should mention 'must be positive'",
                    e.getMessage().contains("must be positive"));
        }
    }
}
