package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Date;

/**
 * Tests for {@link UniqueIdGenerator#getDate(long)}.
 */
public class UniqueIdGenerator_getDate_3_SBDUTest {

    @Test
    public void testGetDate() {
        // Arrange: create a known timestamp and embed it in a synthetic unique ID.
        long expectedTimestamp = System.currentTimeMillis();          // millisecond precision
        long sequenceAndServer = 12_345L;                             // 5‑digit filler (3‑digit seq + 2‑digit server)
        long syntheticId = expectedTimestamp * 100_000L + sequenceAndServer;

        // Act: extract the date from the synthetic ID.
        Date actualDate = UniqueIdGenerator.getDate(syntheticId);

        // Assert: the extracted date must match the original timestamp (to the millisecond).
        assertEquals("The extracted date does not match the original timestamp",
                     new Date(expectedTimestamp), actualDate);
    }
}
