package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.HashSet;
import java.util.Set;

/**
 * Tests for {@link UniqueIdGenerator#getUniqueId()}.
 * The test verifies that:
 * <ul>
 *   <li>Each generated ID is greater than the previous one (strictly increasing).</li>
 *   <li>All generated IDs are unique.</li>
 *   <li>The IDs are positive and have the expected length (at least 15 digits, which covers the
 *       time‑stamp, count and machine‑id portions described in the Javadoc).</li>
 * </ul>
 */
public class UniqueIdGenerator_getUniqueId_1_SBDTest {

    @Test
    public void testGetUniqueId() {
        final int SAMPLE_SIZE = 500;               // enough to cross a millisecond boundary on most machines
        long previous = -1L;
        Set<Long> seen = new HashSet<>(SAMPLE_SIZE);

        for (int i = 0; i < SAMPLE_SIZE; i++) {
            long id = UniqueIdGenerator.getUniqueId();

            // ID must be positive
            assertTrue("Generated ID should be positive", id > 0);

            // IDs must be strictly increasing
            if (previous != -1L) {
                assertTrue("Generated ID should be greater than the previous one", id > previous);
            }
            previous = id;

            // IDs must be unique within this sample
            assertTrue("Generated ID should be unique within the sample", seen.add(id));

            // Basic format check: at least 15 decimal digits (13 for time + 2 for count/machine)
            int digitCount = Long.toString(id).length();
            assertThat("ID should have at least 15 digits", digitCount, Matchers.greaterThanOrEqualTo(15));
        }

        // Final sanity check: the set size must equal the number of generated IDs
        assertEquals("All generated IDs should be distinct", SAMPLE_SIZE, seen.size());
    }
}
