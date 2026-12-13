package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Date;

/**
 * Tests for {@link UniqueIdGenerator#getDate19(long)}.
 *
 * The {@code UniqueIdGenerator} creates a 19‑digit identifier where the first 13 digits
 * represent the epoch millisecond timestamp and the last 6 digits are a sequence counter.
 * This test builds a known identifier manually and verifies that {@code getDate19}
 * extracts the original timestamp correctly.
 */
public class UniqueIdGenerator_getDate19_4_STest {

    @Test
    public void testGetDate19() {
        // Known timestamp (2021‑01‑01T00:00:00.123Z)
        long expectedMillis = 1609459200123L;
        // Arbitrary counter value (must be less than 1_000_000)
        long counter = 42L;

        // Build the 19‑digit unique id: timestamp * 1_000_000 + counter
        long uniqueId = expectedMillis * 1_000_000L + counter;

        // Invoke the method under test
        Date actualDate = UniqueIdGenerator.getDate19(uniqueId);

        // Verify that the extracted date matches the original timestamp
        assertNotNull("The returned Date should not be null", actualDate);
        assertEquals("The extracted timestamp does not match the expected value",
                     new Date(expectedMillis), actualDate);
    }
}
