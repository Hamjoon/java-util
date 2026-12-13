package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;

import java.time.Instant;
import java.time.Duration;

/**
 * Tests for {@link UniqueIdGenerator#getInstant19(long)}.
 */
public class UniqueIdGenerator_getInstant19_6_SDUTest {

    @Test
    public void testGetInstant19() {
        // ----- happy path: generate a valid ID and extract its instant -----
        long id = UniqueIdGenerator.getUniqueId19();
        Instant extracted = UniqueIdGenerator.getInstant19(id);

        // The extracted instant should be very close to the current time.
        // Allow a small window (e.g., 200 ms) to accommodate execution delay.
        Instant now = Instant.now();
        long diffMillis = Math.abs(Duration.between(now, extracted).toMillis());
        assertTrue("Extracted instant should be within 200 ms of now, diff=" + diffMillis,
                diffMillis < 200);

        // ----- error path: pass an obviously invalid ID and expect an exception -----
        long invalidId = 123L; // far too short to be a valid 19‑digit ID
        try {
            UniqueIdGenerator.getInstant19(invalidId);
            fail("Expected IllegalArgumentException for an invalid ID");
        } catch (IllegalArgumentException expected) {
            // Expected exception – test passes
        }
    }
}
