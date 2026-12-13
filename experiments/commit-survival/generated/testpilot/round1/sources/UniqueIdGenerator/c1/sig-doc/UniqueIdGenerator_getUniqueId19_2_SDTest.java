package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashSet;
import java.util.Set;

/**
 * Tests for {@link UniqueIdGenerator#getUniqueId19()}.
 * The method must return a strictly increasing 19‑digit positive long.
 */
public class UniqueIdGenerator_getUniqueId19_2_SDTest {

    @Test
    public void testGetUniqueId19() {
        // First call – capture baseline value
        long first = UniqueIdGenerator.getUniqueId19();
        assertTrue("First ID should be non‑negative", first >= 0);
        assertEquals("First ID should be 19 digits long", 19, Long.toString(first).length());

        // Second call – must be greater than the first
        long second = UniqueIdGenerator.getUniqueId19();
        assertTrue("Second ID should be greater than first", second > first);
        assertEquals("Second ID should be 19 digits long", 19, Long.toString(second).length());

        // Generate a batch of IDs and verify strict monotonic increase and uniqueness
        final int BATCH_SIZE = 5_000;
        Set<Long> seen = new HashSet<>(BATCH_SIZE);
        long previous = second;
        seen.add(first);
        seen.add(second);

        for (int i = 0; i < BATCH_SIZE; i++) {
            long id = UniqueIdGenerator.getUniqueId19();
            // each ID must be greater than the previous one
            assertTrue("ID at index " + i + " should be greater than previous", id > previous);
            // each ID must be 19 digits long
            assertEquals("ID at index " + i + " should be 19 digits long", 19, Long.toString(id).length());
            // each ID must be unique
            assertTrue("ID at index " + i + " should be unique", seen.add(id));
            previous = id;
        }

        // Sanity check: total number of distinct IDs equals expected count
        assertEquals("Total distinct IDs should match generated count",
                BATCH_SIZE + 2, seen.size());
    }
}
