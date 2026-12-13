package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashSet;
import java.util.Set;

/**
 * Tests for {@link UniqueIdGenerator#getUniqueId19()}.
 */
public class UniqueIdGenerator_getUniqueId19_2_SBDTest {

    @Test
    public void testGetUniqueId19() {
        final int SAMPLE_SIZE = 500;               // enough iterations to hit count rollover in the same ms
        long previous = -1L;
        Set<Long> seen = new HashSet<>(SAMPLE_SIZE);

        for (int i = 0; i < SAMPLE_SIZE; i++) {
            long id = UniqueIdGenerator.getUniqueId19();

            // 1. ID must be positive (19‑digit numbers are always > 0 until year 2286)
            assertTrue("ID should be positive", id > 0);

            // 2. ID must be at least 19 digits long (i.e., >= 10^18)
            // Upper bound cannot be expressed as a long literal because 10^19 exceeds Long.MAX_VALUE.
            assertTrue("ID should have at least 19 digits", id >= 1_000_000_000_000_000_000L);

            // 3. IDs must be strictly increasing
            if (previous != -1L) {
                assertTrue("IDs must be strictly increasing", id > previous);
            }
            previous = id;

            // 4. No duplicate IDs in this sample
            assertTrue("Duplicate ID detected", seen.add(id));
        }

        // Additional sanity: ensure we collected the expected number of unique IDs
        assertEquals("Unexpected number of unique IDs", SAMPLE_SIZE, seen.size());
    }
}
