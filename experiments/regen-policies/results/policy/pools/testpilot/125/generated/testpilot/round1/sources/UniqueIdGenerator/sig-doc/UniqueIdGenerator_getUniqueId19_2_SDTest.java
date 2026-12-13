package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashSet;
import java.util.Set;

/**
 * Tests for {@link UniqueIdGenerator#getUniqueId19()}.
 */
public class UniqueIdGenerator_getUniqueId19_2_SDTest {

    @Test
    public void testGetUniqueId19() {
        // Capture a rough lower bound for the timestamp component.
        long lowerBound = System.currentTimeMillis();

        // Generate a series of IDs.
        int count = 200;
        long[] ids = new long[count];
        for (int i = 0; i < count; i++) {
            ids[i] = UniqueIdGenerator.getUniqueId19();
        }

        // Verify that all IDs are unique.
        Set<Long> uniq = new HashSet<>();
        for (long id : ids) {
            assertTrue("Duplicate ID detected", uniq.add(id));
        }

        // Verify monotonic increase.
        for (int i = 1; i < count; i++) {
            assertTrue("IDs are not monotonically increasing", ids[i] > ids[i - 1]);
        }

        // Verify the internal structure of each ID.
        for (long id : ids) {
            // The lower 6 digits encode sequence (4 digits) and serverId (2 digits).
            long lowerSix = id % 1_000_000L;
            long sequence = lowerSix / 100L;      // 4‑digit sequence
            long serverId = lowerSix % 100L;      // 2‑digit server id

            assertTrue("Sequence out of range: " + sequence, sequence >= 0 && sequence <= 9_999);
            assertTrue("ServerId out of range: " + serverId, serverId >= 0 && serverId <= 99);

            // The remaining higher‑order digits encode the timestamp (13 digits).
            long timestamp = id / 1_000_000L;
            long now = System.currentTimeMillis();

            // Timestamp should be within a reasonable window (±2 seconds) of the current time.
            assertTrue("Timestamp too early: " + timestamp, timestamp >= lowerBound);
            assertTrue("Timestamp too far in the future: " + timestamp, timestamp <= now + 2000);
        }
    }
}
