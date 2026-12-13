package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Date;

/**
 * Tests for {@link UniqueIdGenerator#getDate19(long)}.
 */
public class UniqueIdGenerator_getDate19_4_STest {

    @Test
    public void testGetDate19() {
        // Arrange: create a known timestamp and a counter.
        long expectedTimestamp = 1622548800123L; // 2021-06-01T12:00:00.123Z
        long counter = 123456L;                  // any 6‑digit counter

        // The 19‑digit unique id is composed of the timestamp (13 digits) followed by the counter (6 digits).
        long uniqueId = expectedTimestamp * 1_000_000L + counter;

        // Act: extract the date from the unique id.
        Date actualDate = UniqueIdGenerator.getDate19(uniqueId);

        // Assert: the extracted date must match the original timestamp.
        assertNotNull("The returned Date should not be null", actualDate);
        assertEquals("The extracted timestamp does not match the expected value",
                     expectedTimestamp, actualDate.getTime());

        // Additional sanity check: a unique id with a zero counter should yield the same date.
        long uniqueIdZeroCounter = expectedTimestamp * 1_000_000L;
        Date dateZeroCounter = UniqueIdGenerator.getDate19(uniqueIdZeroCounter);
        assertEquals("Zero‑counter unique id should produce the same date",
                     expectedTimestamp, dateZeroCounter.getTime());
    }
}
