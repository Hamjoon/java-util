package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;

public class UniqueIdGenerator_getUniqueId19_2_SDUTest {

    @Test
    public void testGetUniqueId19() {
        // Verify basic format and component ranges
        long id = UniqueIdGenerator.getUniqueId19();

        // Extract components based on the documented layout:
        // [timestamp:13 digits][sequence:4 digits][serverId:2 digits]
        // timestamp occupies the high‑order 13 digits, i.e. id / 1_000_000
        long timestamp = id / 1_000_000L;
        long remainder  = id % 1_000_000L;
        long sequence   = remainder / 100L;   // 4‑digit sequence
        long serverId   = remainder % 100L;   // 2‑digit server id

        // Timestamp should be close to the current system time (allow a small drift)
        long now = System.currentTimeMillis();
        assertTrue("Timestamp should be within ±10 ms of now", Math.abs(timestamp - now) <= 10);

        // Sequence must be within its 4‑digit range
        assertTrue("Sequence should be between 0 and 9999 inclusive", sequence >= 0 && sequence <= 9_999);

        // Server id must be within its 2‑digit range
        assertTrue("ServerId should be between 0 and 99 inclusive", serverId >= 0 && serverId <= 99);

        // Verify monotonic increase over a burst of calls
        long previous = id;
        for (int i = 0; i < 100; i++) {
            long next = UniqueIdGenerator.getUniqueId19();
            assertTrue("IDs must be strictly increasing", next > previous);
            previous = next;
        }

        // Verify that extracting the timestamp from the last generated ID yields a plausible value
        long extractedTimestamp = UniqueIdGenerator.getDate19(previous).getTime();
        assertEquals("Extracted timestamp should match the encoded timestamp",
                previous / 1_000_000L, extractedTimestamp);
    }
}
