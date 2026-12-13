package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.HashSet;

/**
 * Tests for {@link UniqueIdGenerator#getUniqueId()}.
 */
public class UniqueIdGenerator_getUniqueId_1_STest {

    @Test
    public void testGetUniqueId() {
        final int COUNT = 1000;
        long previous = -1L;
        Set<Long> seen = new HashSet<>(COUNT);

        for (int i = 0; i < COUNT; i++) {
            long id = UniqueIdGenerator.getUniqueId();

            // IDs must be strictly increasing
            assertTrue("Generated ID should be greater than the previous one", id > previous);
            previous = id;

            // IDs must be unique
            assertTrue("Generated ID should be unique", seen.add(id));
        }

        // Verify we collected exactly COUNT distinct IDs
        assertEquals("Number of distinct IDs should match the number generated", COUNT, seen.size());
    }
}
