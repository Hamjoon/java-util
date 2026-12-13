package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;

import java.util.Date;

import static org.junit.Assert.*;

public class UniqueIdGenerator_getUniqueId19_2_SBUTest {

    @Test
    public void testGetUniqueId19() {
        // First generated ID
        long id1 = UniqueIdGenerator.getUniqueId19();

        // ---- Basic format checks ----
        // Must be exactly 19 digits
        assertEquals("ID should be 19 digits long", 19, String.valueOf(id1).length());

        // Extract the timestamp part and verify it is close to the current time
        Date tsDate = UniqueIdGenerator.getDate19(id1);
        assertNotNull("Timestamp extraction should not be null", tsDate);
        long now = System.currentTimeMillis();
        // Allow a small drift (the call may span a few milliseconds)
        assertTrue("Timestamp should be within ±200 ms of now",
                Math.abs(tsDate.getTime() - now) < 200);

        // Server‑ID occupies the lowest two digits (0‑99)
        int serverId = (int) (id1 % 100);
        assertTrue("Server ID should be between 0 and 99", serverId >= 0 && serverId <= 99);

        // ---- Monotonicity and sequence checks ----
        long previous = id1;
        for (int i = 0; i < 5; i++) {
            long next = UniqueIdGenerator.getUniqueId19();

            // IDs must be strictly increasing
            assertTrue("Subsequent ID must be greater than previous", next > previous);

            // Still 19 digits
            assertEquals("ID should remain 19 digits long", 19, String.valueOf(next).length());

            // The difference between two IDs should be a multiple of 100
            // (because the sequence part is multiplied by 100 and serverId is constant)
            assertEquals("Difference between IDs should be divisible by 100",
                    0, (next - previous) % 100);

            // Server ID part must stay the same across calls
            assertEquals("Server ID should stay constant", serverId, (int) (next % 100));

            previous = next;
        }
    }
}
