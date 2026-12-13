package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.HashSet;
import java.util.Set;

/**
 * Tests for {@link UniqueIdGenerator#getUniqueId()}.
 */
public class UniqueIdGenerator_getUniqueId_1_SBDTest {

    @Test
    public void testGetUniqueId() {
        // Verify that two consecutive calls produce a strictly increasing value.
        long first = UniqueIdGenerator.getUniqueId();
        long second = UniqueIdGenerator.getUniqueId();
        assertTrue("Second ID should be greater than first", second > first);

        // Generate a batch of IDs and ensure they are all unique and strictly increasing.
        final int COUNT = 1000;
        Set<Long> seen = new HashSet<>(COUNT);
        long previous = second; // start from the last value we already obtained

        for (int i = 0; i < COUNT; i++) {
            long id = UniqueIdGenerator.getUniqueId();

            // IDs must be strictly increasing.
            assertTrue("ID at iteration " + i + " should be greater than previous", id > previous);
            previous = id;

            // IDs must be unique.
            assertTrue("Duplicate ID detected at iteration " + i, seen.add(id));
        }

        // The set size should match the number of generated IDs.
        assertEquals("All generated IDs should be unique", COUNT, seen.size());
    }
}
