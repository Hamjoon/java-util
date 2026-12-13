package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashSet;
import java.util.Set;

/**
 * Tests for {@link UniqueIdGenerator#getUniqueId19()}.
 */
public class UniqueIdGenerator_getUniqueId19_2_STest {

    @Test
    public void testGetUniqueId19() {
        // Verify that a series of generated IDs are positive, 19‑digit numbers and are all unique.
        Set<Long> seen = new HashSet<>();
        final int iterations = 1000;

        for (int i = 0; i < iterations; i++) {
            long id = UniqueIdGenerator.getUniqueId19();

            // ID must be positive
            assertTrue("Generated ID should be positive", id > 0L);

            // ID must be exactly 19 digits when rendered as a decimal string
            String idStr = Long.toString(id);
            assertEquals("Generated ID should have 19 digits", 19, idStr.length());

            // ID must be unique across calls
            assertTrue("Generated ID should be unique across calls", seen.add(id));
        }

        // Sanity check: we really did collect the expected number of distinct IDs
        assertEquals("All generated IDs should be distinct", iterations, seen.size());
    }
}
