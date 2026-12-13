package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;

public class UniqueIdGenerator_getUniqueId_1_SBUTest {

    @Test
    public void testGetUniqueId() {
        // First ID – capture its components
        long first = UniqueIdGenerator.getUniqueId();
        long timestamp1 = first / 100_000L;
        long seq1 = (first % 100_000L) / 100L;
        long server1 = first % 100L;

        // Server id must be a two‑digit value (0‑99)
        assertTrue("Server id out of range: " + server1, server1 >= 0 && server1 < 100);

        // Timestamp part should be close to the current system time
        long now = System.currentTimeMillis();
        assertTrue("Timestamp far from current time: " + timestamp1,
                Math.abs(now - timestamp1) < 200); // 200 ms tolerance

        // Second ID – should be greater than the first
        long second = UniqueIdGenerator.getUniqueId();
        assertTrue("Second ID not greater than first", second > first);

        long timestamp2 = second / 100_000L;
        long seq2 = (second % 100_000L) / 100L;
        long server2 = second % 100L;

        // Server id must stay the same across calls
        assertEquals("Server id changed between calls", server1, server2);

        // Timestamp must be non‑decreasing
        assertTrue("Timestamp decreased", timestamp2 >= timestamp1);
        // If timestamp is the same, the sequence part must increase
        if (timestamp2 == timestamp1) {
            assertTrue("Sequence did not increase within same millisecond", seq2 > seq1);
        }

        // Generate a burst of IDs and verify strict monotonic increase
        long previous = second;
        for (int i = 0; i < 1000; i++) {
            long id = UniqueIdGenerator.getUniqueId();
            assertTrue("IDs not strictly increasing at iteration " + i, id > previous);
            previous = id;
        }
    }
}
