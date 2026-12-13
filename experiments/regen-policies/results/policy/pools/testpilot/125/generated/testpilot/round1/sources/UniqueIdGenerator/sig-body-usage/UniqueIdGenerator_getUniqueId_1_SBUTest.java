package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;

public class UniqueIdGenerator_getUniqueId_1_SBUTest {

    @Test
    public void testGetUniqueId() {
        // Generate a series of IDs and verify monotonic increase,
        // constant serverId, and correct handling of the sequence counter.
        final int ITERATIONS = 2_000; // exceed the 0‑999 sequence range to hit rollover
        long previousId = -1L;
        long previousTimestamp = -1L;
        int previousCount = -1;
        long serverId = -1L;

        for (int i = 0; i < ITERATIONS; i++) {
            long id = UniqueIdGenerator.getUniqueId();

            // IDs must be strictly increasing
            assertTrue("ID not increasing at iteration " + i, id > previousId);

            // Decompose the ID according to the generator's format:
            //   timestamp = id / 100_000
            //   count     = (id / 100) % 1_000
            //   serverId  = id % 100
            long timestamp = id / 100_000L;
            int count = (int) ((id / 100L) % 1_000L);
            long sid = id % 100L;

            // Server ID should be stable across calls
            if (i == 0) {
                serverId = sid;
            } else {
                assertEquals("Server ID changed at iteration " + i, serverId, sid);
            }

            // If we are still in the same millisecond, the count must increment by 1 (mod 1000)
            if (previousTimestamp == timestamp) {
                int expected = (previousCount + 1) % 1_000;
                assertEquals("Count not incremented within same millisecond at iteration " + i,
                             expected, count);
            } else {
                // New millisecond – count must reset to 0
                assertEquals("Count not reset on new millisecond at iteration " + i,
                             0, count);
            }

            // Prepare for next iteration
            previousId = id;
            previousTimestamp = timestamp;
            previousCount = count;
        }
    }
}
