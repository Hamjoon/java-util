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

        // Verify that an obviously invalid ID causes an IllegalArgumentException.
        try {
            UniqueIdGenerator.getDate19(0L); // 0 cannot be a valid 19‑digit ID
            fail("Expected IllegalArgumentException for an invalid ID");
        } catch (IllegalArgumentException expected) {
            // Expected path – test passes.
        }
    }
}
