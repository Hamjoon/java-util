package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Date;

/**
 * Tests for {@link UniqueIdGenerator#getDate(long)}.
 */
public class UniqueIdGenerator_getDate_3_SUTest {

    @Test
    public void testGetDate() {
        // ----- Test 1: deterministic ID built from known components -----
        long now = System.currentTimeMillis();
        int sequence = 7;   // 3‑digit sequence (0‑999)
        int serverId = 12;  // 2‑digit server id (0‑99)

        // Build an ID that follows the documented format:
        //   timestampMs (13‑14 digits) | sequence (3 digits) | serverId (2 digits)
        //   => timestamp * 100_000 + sequence * 100 + serverId
        long deterministicId = now * 100_000L + sequence * 100L + serverId;

        Date extracted = UniqueIdGenerator.getDate(deterministicId);
        assertEquals("The extracted date should match the original timestamp",
                     now, extracted.getTime());

        // ----- Test 2: ID produced by the library itself -----
        long generatedId = UniqueIdGenerator.getUniqueId();
        Date generatedDate = UniqueIdGenerator.getDate(generatedId);
        long generatedTimestamp = generatedId / 100_000L; // timestamp part per spec

        assertEquals("Date from library‑generated ID must equal the timestamp part",
                     generatedTimestamp, generatedDate.getTime());

        // The timestamp should be very close to the current time (within a few seconds)
        long nowAfter = System.currentTimeMillis();
        assertTrue("Timestamp should be between the start and end of the test",
                   generatedTimestamp >= now && generatedTimestamp <= nowAfter);
    }
}
