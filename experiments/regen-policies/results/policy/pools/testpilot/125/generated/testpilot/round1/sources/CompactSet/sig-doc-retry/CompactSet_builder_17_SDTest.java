package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;

import java.util.Arrays;

import static org.junit.Assert.*;

public class CompactSet_builder_17_SDTest {

    @Test
    public void testBuilder() {
        // Build a CompactSet with a few elements, including a duplicate, using the builder API.
        CompactSet<String> set = CompactSet.<String>builder()
                .addAll(Arrays.asList("alpha", "beta", "alpha")) // duplicate – should be ignored by the set semantics
                .build();

        // Verify that the set contains exactly the distinct elements we added.
        assertEquals("Set should contain exactly 2 distinct elements", 2, set.size());
        assertTrue("Set should contain 'alpha'", set.contains("alpha"));
        assertTrue("Set should contain 'beta'", set.contains("beta"));
        assertFalse("Set should not contain an element that was never added", set.contains("gamma"));

        // Verify that the builder creates a fresh instance each time (no shared mutable state).
        CompactSet<String> anotherSet = CompactSet.<String>builder()
                .addAll(Arrays.asList("delta"))
                .build();

        assertEquals("Second set should contain only the element added to its own builder", 1, anotherSet.size());
        assertTrue("Second set should contain 'delta'", anotherSet.contains("delta"));
        assertFalse("First set should not be affected by the second builder", set.contains("delta"));
    }
}
