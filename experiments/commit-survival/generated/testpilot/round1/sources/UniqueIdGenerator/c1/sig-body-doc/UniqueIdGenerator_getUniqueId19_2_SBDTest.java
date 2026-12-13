package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.HashSet;
import java.util.Set;

/**
 * Tests for {@link UniqueIdGenerator#getUniqueId19()}.
 */
public class UniqueIdGenerator_getUniqueId19_2_SBDTest {

    @Test
    public void testGetUniqueId19() {
        // First ID – basic sanity checks
        long first = UniqueIdGenerator.getUniqueId19();
        assertTrue("First ID should be non‑negative", first >= 0);
        assertThat("First ID should have exactly 19 digits", String.valueOf(first).length(), Matchers.is(19));

        // Collect IDs to verify uniqueness and monotonic increase
        Set<Long> seen = new HashSet<>();
        seen.add(first);
        long previous = first;

        // Generate a batch of IDs and validate each one
        for (int i = 0; i < 1000; i++) {
            long id = UniqueIdGenerator.getUniqueId19();

            // IDs must be strictly increasing
            assertTrue("ID should be greater than the previous one", id > previous);

            // Each ID must be 19 digits long
            assertThat("ID should have exactly 19 digits", String.valueOf(id).length(), Matchers.is(19));

            // IDs must be unique
            assertTrue("ID should be unique across calls", seen.add(id));

            previous = id;
        }
    }
}
