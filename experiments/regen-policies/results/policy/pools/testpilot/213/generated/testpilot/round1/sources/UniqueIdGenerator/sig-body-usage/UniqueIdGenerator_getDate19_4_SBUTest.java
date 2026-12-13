package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Date;

public class UniqueIdGenerator_getDate19_4_SBUTest {

    @Test
    public void testGetDate19() {
        // ----- Scenario 1: known timestamp with non‑zero sequence and server id -----
        long timestampMs = 1_622_548_800_123L; // arbitrary epoch‑millis value
        int sequence = 1234;                  // 4‑digit sequence
        int serverId = 56;                    // 2‑digit server id

        // Build the 19‑digit id: timestampMs * 1_000_000 + sequence * 100 + serverId
        long uniqueId19 = timestampMs * 1_000_000L + sequence * 100L + serverId;

        Date expectedDate = new Date(timestampMs);
        Date actualDate = UniqueIdGenerator.getDate19(uniqueId19);

        assertEquals("The extracted Date should match the original timestamp", expectedDate, actualDate);

        // ----- Scenario 2: zero id (epoch) -----
        long zeroId = 0L;
        Date epoch = new Date(0L);
        assertEquals("Zero id should map to epoch (1970‑01‑01)", epoch, UniqueIdGenerator.getDate19(zeroId));
    }
}
