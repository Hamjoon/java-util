package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashSet;
import java.util.Set;
import java.util.ArrayList;
import java.util.Collections;

/**
 * Tests for {@link UniqueIdGenerator#getUniqueId19()}.
 */
public class UniqueIdGenerator_getUniqueId19_2_SDTest {

    @Test
    public void testGetUniqueId19() {
        final int ITERATIONS = 1_000;
        Set<Long> seen = new HashSet<>(ITERATIONS);
        ArrayList<Long> ordered = new ArrayList<>(ITERATIONS);

        // Generate a batch of IDs
        for (int i = 0; i < ITERATIONS; i++) {
            long id = UniqueIdGenerator.getUniqueId19();
            // uniqueness
            assertTrue("Duplicate ID generated: " + id, seen.add(id));
            ordered.add(id);
        }

        // Verify monotonic increase
        Collections.sort(ordered);
        for (int i = 1; i < ordered.size(); i++) {
            assertTrue("IDs are not strictly increasing: " + ordered.get(i-1) + " >= " + ordered.get(i),
                       ordered.get(i-1) < ordered.get(i));
        }

        // Verify structure of the ID
        long now = System.currentTimeMillis();
        for (long id : ordered) {
            // timestamp component (first 13 digits) = id / 1_000_000
            long timestamp = id / 1_000_000L;
            // The timestamp should be close to the current time (allow a small drift)
            assertTrue("Timestamp component out of expected range: " + timestamp,
                       timestamp >= now - 50 && timestamp <= now + 50);

            // last 6 digits = sequence (4 digits) + serverId (2 digits)
            long lowSix = id % 1_000_000L;
            assertTrue("Low‑six‑digit component out of range: " + lowSix, lowSix >= 0 && lowSix < 1_000_000L);

            // Extract sequence and serverId to sanity‑check their limits
            long sequence = lowSix / 100L;          // 4‑digit sequence
            long serverId = lowSix % 100L;          // 2‑digit server id
            assertTrue("Sequence out of range: " + sequence, sequence >= 0 && sequence <= 9_999);
            assertTrue("ServerId out of range: " + serverId, serverId >= 0 && serverId <= 99);
        }
    }
}
