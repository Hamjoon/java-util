package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.HashSet;

/**
 * Tests for {@link UniqueIdGenerator#getUniqueId19()}.
 */
public class UniqueIdGenerator_getUniqueId19_2_STest {

    @Test
    public void testGetUniqueId19() {
        // Obtain two consecutive IDs and perform basic sanity checks.
        long id1 = UniqueIdGenerator.getUniqueId19();
        long id2 = UniqueIdGenerator.getUniqueId19();

        // IDs should be positive.
        assertTrue("First ID should be positive", id1 > 0);
        assertTrue("Second ID should be positive", id2 > 0);

        // Two consecutive calls should not return the same value.
        assertNotEquals("Two consecutive IDs should differ", id1, id2);

        // Verify that the IDs have exactly 19 decimal digits.
        long lowerBound = 1_000_000_000_000_000_000L; // 10^18 (smallest 19‑digit number)
        long upperBound = Long.MAX_VALUE;           // largest value that fits in a signed long (still 19 digits)
        assertTrue("First ID should be a 19‑digit number", id1 >= lowerBound && id1 <= upperBound);
        assertTrue("Second ID should be a 19‑digit number", id2 >= lowerBound && id2 <= upperBound);

        // Stress test: generate a batch of IDs and ensure each is unique.
        Set<Long> seen = new HashSet<>();
        // Include the two IDs already generated.
        assertTrue("First ID should be unique in the set", seen.add(id1));
        assertTrue("Second ID should be unique in the set", seen.add(id2));

        for (int i = 0; i < 1000; i++) {
            long id = UniqueIdGenerator.getUniqueId19();
            assertTrue("Generated ID should be unique across calls", seen.add(id));
        }
    }
}
