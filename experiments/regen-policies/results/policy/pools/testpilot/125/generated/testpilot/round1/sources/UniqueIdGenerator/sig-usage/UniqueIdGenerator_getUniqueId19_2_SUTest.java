package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;

public class UniqueIdGenerator_getUniqueId19_2_SUTest {

    @Test
    public void testGetUniqueId19() {
        // First call – capture the generated id and decompose it
        long id1 = UniqueIdGenerator.getUniqueId19();

        // Decompose according to the documented format:
        // timestampMs (13 digits) | sequence (4 digits) | serverId (2 digits)
        long timestamp1 = id1 / 1_000_000L;                 // first 13 digits
        long seqAndServer1 = id1 % 1_000_000L;              // last 6 digits
        long sequence1 = seqAndServer1 / 100L;             // next 4 digits
        long serverId1 = seqAndServer1 % 100L;             // last 2 digits

        // Basic sanity checks on each component
        long now = System.currentTimeMillis();
        // timestamp should be within a reasonable window (1 second) of the current time
        assertTrue("Timestamp should be recent", Math.abs(now - timestamp1) < 1000);
        // sequence must be a 4‑digit number (0‑9999)
        assertTrue("Sequence should be between 0 and 9999", sequence1 >= 0 && sequence1 <= 9_999);
        // serverId must be a 2‑digit number (0‑99)
        assertTrue("ServerId should be between 0 and 99", serverId1 >= 0 && serverId1 <= 99);

        // Second call – ensure monotonic increase and proper formatting
        long id2 = UniqueIdGenerator.getUniqueId19();
        long timestamp2 = id2 / 1_000_000L;
        long seqAndServer2 = id2 % 1_000_000L;
        long sequence2 = seqAndServer2 / 100L;
        long serverId2 = seqAndServer2 % 100L;

        // The overall id must be greater than the previous one
        assertTrue("Second id should be greater than first id", id2 > id1);

        // Timestamp should never go backwards
        assertTrue("Timestamp should not move backwards", timestamp2 >= timestamp1);

        // If the timestamp is the same, the sequence must have increased (or wrapped)
        if (timestamp2 == timestamp1) {
            // Normal case: sequence increments
            assertTrue("Sequence should increase when timestamp unchanged",
                    (sequence2 > sequence1) || (sequence1 == 9_999 && sequence2 == 0));
        }

        // Server id should stay consistent across calls (implementation‑specific but typical)
        assertEquals("ServerId should remain constant", serverId1, serverId2);
    }
}
