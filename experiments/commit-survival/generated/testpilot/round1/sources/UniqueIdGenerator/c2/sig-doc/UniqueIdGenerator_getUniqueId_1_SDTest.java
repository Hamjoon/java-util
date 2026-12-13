package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashSet;
import java.util.Set;

/**
 * Tests for {@link UniqueIdGenerator#getUniqueId()}.
 */
public class UniqueIdGenerator_getUniqueId_1_SDTest {

    @Test
    public void testGetUniqueId() {
        // Generate a series of IDs and verify they are strictly increasing and unique.
        final int COUNT = 1_000;
        long previous = -1L;
        Set<Long> seen = new HashSet<>(COUNT);

        for (int i = 0; i < COUNT; i++) {
            long id = UniqueIdGenerator.getUniqueId();

            // ID must be positive
            assertTrue("Generated ID should be positive", id > 0);

            // IDs must be strictly increasing
            assertTrue("Generated ID should be greater than the previous one", id > previous);
            previous = id;

            // IDs must be unique within this run
            assertTrue("Generated ID should not have been seen before", seen.add(id));
        }

        // Additional sanity check: the number of distinct IDs equals the number generated
        assertEquals("All generated IDs should be distinct", COUNT, seen.size());
    }
}
