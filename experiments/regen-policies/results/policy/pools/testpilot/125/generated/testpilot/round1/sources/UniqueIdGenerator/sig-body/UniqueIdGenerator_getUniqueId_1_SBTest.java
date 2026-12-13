package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;

public class UniqueIdGenerator_getUniqueId_1_SBTest {

    @Test
    public void testGetUniqueId() {
        // Grab the first ID to establish a baseline.
        long previous = UniqueIdGenerator.getUniqueId();

        // Generate a series of IDs and verify that each new ID is strictly greater
        // than the one generated before it. This checks the core contract of
        // getUniqueId(): uniqueness and monotonic increase even when many IDs are
        // produced within the same millisecond.
        for (int i = 0; i < 2000; i++) {
            long current = UniqueIdGenerator.getUniqueId();
            assertTrue("Generated ID should be greater than the previous one", current > previous);
            previous = current;
        }
    }
}
