package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;

public class UniqueIdGenerator_getUniqueId19_2_SBDUTest {

    @Test
    public void testGetUniqueId19() {
        long previousId = -1L;
        long previousTimestamp = -1L;

        // generate a series of IDs and verify monotonic increase and timestamp sanity
        for (int i = 0; i < 20; i++) {
            long id = UniqueIdGenerator.getUniqueId19();

            // each ID must be greater than the previous one (monotonic)
            assertTrue("ID should be greater than previous ID", id > previousId);

            // extract the timestamp component (the high‑order 13 digits)
            long timestamp = id / 1_000_000L;   // because lower 6 digits hold sequence+serverId

            // timestamp must never go backwards
            assertTrue("Timestamp should not decrease", timestamp >= previousTimestamp);

            // sanity check: timestamp should be close to the current system time
            long now = System.currentTimeMillis();
            long delta = Math.abs(timestamp - now);
            assertTrue("Timestamp deviates too far from current time: " + delta + " ms", delta < 100);

            // lower 6 digits must be less than 1_000_000 (they hold sequence*100 + serverId)
            long lowPart = id % 1_000_000L;
            assertTrue("Low part of ID should be less than 1,000,000", lowPart < 1_000_000L);

            // prepare for next iteration
            previousId = id;
            previousTimestamp = timestamp;
        }
    }
}
