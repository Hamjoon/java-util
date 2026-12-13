package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;

public class UniqueIdGenerator_getUniqueId19_2_SBUTest {

    @Test
    public void testGetUniqueId19() {
        // Generate two IDs in rapid succession
        long id1 = UniqueIdGenerator.getUniqueId19();
        long id2 = UniqueIdGenerator.getUniqueId19();

        // ---- Basic sanity checks ----
        // IDs must be positive and strictly increasing
        assertTrue("First ID should be positive", id1 > 0);
        assertTrue("Second ID should be greater than first", id2 > id1);

        // IDs must be exactly 19 digits long
        assertEquals("First ID should have 19 digits", 19, String.valueOf(id1).length());
        assertEquals("Second ID should have 19 digits", 19, String.valueOf(id2).length());

        // ---- Decompose the IDs according to the documented format ----
        // timestamp = most‑significant 13 digits (milliseconds since epoch)
        long ts1 = id1 / 1_000_000L;
        long ts2 = id2 / 1_000_000L;

        // sequence = next 4 digits
        long seq1 = (id1 / 100L) % 10_000L;
        long seq2 = (id2 / 100L) % 10_000L;

        // serverId = last 2 digits
        long serverId1 = id1 % 100L;
        long serverId2 = id2 % 100L;

        // Server ID should be the same for both calls
        assertEquals("Server ID should be consistent", serverId1, serverId2);

        // Timestamp should be close to the current system time (allow a small drift)
        long now = System.currentTimeMillis();
        assertTrue("Timestamp1 should not be in the future", ts1 <= now);
        assertTrue("Timestamp2 should not be in the future", ts2 <= now);
        assertTrue("Timestamp1 should be recent", ts1 >= now - 2000);
        assertTrue("Timestamp2 should be recent", ts2 >= now - 2000);

        // Sequence logic:
        // If both IDs were generated in the same millisecond, the second sequence must be first+1.
        // Otherwise the sequence should have reset to 0 for the new millisecond.
        if (ts1 == ts2) {
            assertEquals("Sequence should increment within same millisecond", seq1 + 1, seq2);
        } else {
            assertEquals("Sequence should reset when millisecond changes", 0L, seq2);
        }

        // Ensure sequence never exceeds its 4‑digit capacity
        assertTrue("Sequence should be within 0‑9999", seq1 >= 0 && seq1 <= 9_999);
        assertTrue("Sequence should be within 0‑9999", seq2 >= 0 && seq2 <= 9_999);
    }
}
