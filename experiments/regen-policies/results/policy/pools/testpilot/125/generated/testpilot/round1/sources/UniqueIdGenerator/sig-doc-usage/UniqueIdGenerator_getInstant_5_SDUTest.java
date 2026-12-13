package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Instant;

/**
 * Tests for {@link UniqueIdGenerator#getInstant(long)}.
 */
public class UniqueIdGenerator_getInstant_5_SDUTest {

    @Test
    public void testGetInstant() {
        // ----- Valid ID -------------------------------------------------------
        // Generate a fresh unique ID and extract its instant.
        long id = UniqueIdGenerator.getUniqueId();
        Instant extracted = UniqueIdGenerator.getInstant(id);

        // The extracted instant should be very close to the current time.
        // Allow a small drift (2 seconds) to accommodate test execution time.
        Instant now = Instant.now();
        long diffMillis = Math.abs(extracted.toEpochMilli() - now.toEpochMilli());
        assertTrue("Extracted instant should be recent (within 2 seconds)", diffMillis < 2000);

        // ----- Invalid ID ------------------------------------------------------
        // An ID that does not follow the expected format should cause an exception.
        long invalidId = -1L; // negative numbers are never produced by getUniqueId()
        try {
            UniqueIdGenerator.getInstant(invalidId);
            fail("Expected IllegalArgumentException for an invalid ID");
        } catch (IllegalArgumentException expected) {
            // Expected path – test passes.
        }
    }
}
