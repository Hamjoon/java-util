package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Instant;

public class UniqueIdGenerator_getInstant19_6_SDUTest {

    @Test
    public void testGetInstant19() {
        // Known components
        long timestamp = 1622547801234L;   // a fixed epoch‑millis value
        int sequence   = 1234;            // 4‑digit sequence
        int serverId   = 56;              // 2‑digit server identifier

        // Build the 19‑digit ID: timestamp(13)·10⁶ + sequence(4)·10² + serverId(2)
        long id = timestamp * 1_000_000L + sequence * 100L + serverId;

        // Verify that the extracted Instant matches the original timestamp
        Instant expected = Instant.ofEpochMilli(timestamp);
        Instant actual   = UniqueIdGenerator.getInstant19(id);
        assertEquals("Instant extracted from ID does not match the original timestamp", expected, actual);

        // Verify that an ID that is too short simply yields the epoch instant
        // (the current implementation does not throw an exception for short IDs)
        long invalidId = 123L; // far too short to contain a 13‑digit timestamp
        Instant expectedForInvalid = Instant.EPOCH; // timestamp part will be 0
        Instant actualForInvalid   = UniqueIdGenerator.getInstant19(invalidId);
        assertEquals("Short ID should result in the epoch instant", expectedForInvalid, actualForInvalid);
    }
}
