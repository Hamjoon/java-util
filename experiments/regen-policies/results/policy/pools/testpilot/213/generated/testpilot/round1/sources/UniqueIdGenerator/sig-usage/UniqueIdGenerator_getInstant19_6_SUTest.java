package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import java.time.Instant;
import static org.junit.Assert.*;

public class UniqueIdGenerator_getInstant19_6_SUTest {

    @Test
    public void testGetInstant19() {
        // Generate a 19‑digit unique id
        long id19 = UniqueIdGenerator.getUniqueId19();

        // The timestamp portion occupies the most‑significant 13 digits.
        // It can be obtained by discarding the last 6 digits (sequence 4 + serverId 2).
        long timestampMs = id19 / 1_000_000L;   // 10^6 = 1_000_000

        // Expected Instant derived directly from the timestamp part
        Instant expected = Instant.ofEpochMilli(timestampMs);

        // Actual Instant returned by the method under test
        Instant actual = UniqueIdGenerator.getInstant19(id19);

        // Verify that the extracted instant matches the expected one
        assertNotNull("Instant should not be null", actual);
        assertEquals("Instant extracted from ID does not match timestamp part", expected, actual);
    }
}
