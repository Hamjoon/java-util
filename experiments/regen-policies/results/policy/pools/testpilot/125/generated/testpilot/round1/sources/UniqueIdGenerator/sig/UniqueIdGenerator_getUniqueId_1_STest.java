package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

// com.cedarsoftware.util.UniqueIdGenerator
// public static long getUniqueId()
public class UniqueIdGenerator_getUniqueId_1_STest {

    @Test
    public void testGetUniqueId() {
        // Obtain the first ID and verify it is non‑negative.
        long first = UniqueIdGenerator.getUniqueId();
        assertTrue("First ID should be non‑negative", first >= 0);

        // Subsequent IDs should be strictly increasing.
        long previous = first;
        for (int i = 0; i < 1000; i++) {
            long next = UniqueIdGenerator.getUniqueId();
            assertThat("IDs must be strictly increasing", next, Matchers.greaterThan(previous));
            previous = next;
        }
    }
}
