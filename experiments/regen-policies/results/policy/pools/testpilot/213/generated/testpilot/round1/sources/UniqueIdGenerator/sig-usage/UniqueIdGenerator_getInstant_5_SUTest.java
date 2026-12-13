package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.time.Instant;

/**
 * Tests for {@link UniqueIdGenerator#getInstant(long)}.
 */
public class UniqueIdGenerator_getInstant_5_SUTest {

    @Test
    public void testGetInstant() {
        // Generate a valid unique ID using the public API.
        long id = UniqueIdGenerator.getUniqueId();

        // Convert the ID back to an Instant.
        Instant instant = UniqueIdGenerator.getInstant(id);
        assertNotNull("Instant should not be null for a valid ID", instant);

        // The timestamp embedded in the ID is in milliseconds.
        long idMillis = instant.toEpochMilli();
        long nowMillis = System.currentTimeMillis();

        // The generated ID should represent a time very close to “now”.
        // Allow a small drift (2 seconds) to accommodate test execution time.
        long diff = Math.abs(nowMillis - idMillis);
        assertTrue("Timestamp extracted from ID should be recent (diff=" + diff + " ms)", diff < 2000L);

        // Verify that an obviously invalid ID (negative) results in an exception.
        try {
            UniqueIdGenerator.getInstant(-1L);
            fail("Expected IllegalArgumentException for a negative ID");
        } catch (IllegalArgumentException expected) {
            // Expected path – nothing to do.
        }
    }
}
