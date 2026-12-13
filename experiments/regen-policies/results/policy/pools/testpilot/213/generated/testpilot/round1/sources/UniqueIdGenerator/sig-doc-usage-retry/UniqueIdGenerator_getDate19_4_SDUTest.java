package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Date;

/**
 * Tests for {@link UniqueIdGenerator#getDate19(long)}.
 */
public class UniqueIdGenerator_getDate19_4_SDUTest {

    @Test
    public void testGetDate19() {
        // Generate a 19‑digit unique ID using the public API.
        long id = UniqueIdGenerator.getUniqueId19();

        // Extract the timestamp part as a Date.
        Date extracted = UniqueIdGenerator.getDate19(id);
        assertNotNull("The extracted Date must not be null", extracted);

        // The extracted time should be very close to the current system time.
        long now = System.currentTimeMillis();
        long diff = Math.abs(extracted.getTime() - now);
        // Allow a small drift (e.g., 200 ms) to accommodate execution time.
        assertTrue("Extracted time should be within 200 ms of now, diff=" + diff,
                diff < 200);
    }

    @Test
    public void testGetDate19WithZeroId() {
        // An ID of 0 is not a valid 19‑digit ID, but the current implementation
        // returns the epoch (1970‑01‑01T00:00:00Z) rather than throwing.
        Date epoch = UniqueIdGenerator.getDate19(0L);
        assertNotNull("Date returned for ID 0 must not be null", epoch);
        assertEquals("Date for ID 0 should be the epoch (time = 0)", 0L, epoch.getTime());
    }

    @Test
    public void testGetDate19WithNegativeId() {
        // Negative IDs are considered invalid and should trigger an exception.
        try {
            UniqueIdGenerator.getDate19(-1L);
            fail("Expected IllegalArgumentException for a negative ID");
        } catch (IllegalArgumentException expected) {
            // Expected path – test passes.
        }
    }
}
