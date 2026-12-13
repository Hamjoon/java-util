package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Instant;

public class UniqueIdGenerator_getInstant19_6_SBDUTest {

    @Test
    public void testGetInstant19() {
        // ----- Valid ID -----
        // Choose a known epoch millisecond value.
        long epochMilli = 1_600_000_000_000L; // 2020-09-13T12:26:40Z
        // The UniqueIdGenerator encodes the timestamp in the high‑order digits:
        // uniqueId19 = epochMilli * 1_000_000 + sequenceAndServerId
        long uniqueId19 = epochMilli * 1_000_000L + 12345L; // extra low‑order bits are ignored for the instant

        Instant expected = Instant.ofEpochMilli(epochMilli);
        Instant actual = UniqueIdGenerator.getInstant19(uniqueId19);

        assertEquals("Instant extracted from valid uniqueId19 should match the original epoch milli", expected, actual);

        // ----- Invalid (negative) ID -----
        try {
            UniqueIdGenerator.getInstant19(-1L);
            fail("Expected IllegalArgumentException for negative uniqueId19");
        } catch (IllegalArgumentException e) {
            // Expected exception – test passes
            assertEquals("Invalid uniqueId19: must be positive", e.getMessage());
        }
    }
}
