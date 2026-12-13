package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class CompactSet_builder_18_SDTest {

    @Test
    public void testBuilder() {
        // Obtain a builder for a CompactSet of Strings
        CompactSet.Builder<String> builder = CompactSet.builder();

        // Add elements, deliberately inserting a duplicate to verify deduplication
        builder.add("alpha");
        builder.add("beta");
        builder.add("alpha"); // duplicate – should be ignored in the final set

        // Build the immutable CompactSet
        CompactSet<String> set = builder.build();

        // The resulting set must contain only the unique elements
        assertEquals("Set should contain exactly 2 unique elements", 2, set.size());
        assertTrue("Set should contain 'alpha'", set.contains("alpha"));
        assertTrue("Set should contain 'beta'", set.contains("beta"));

        // Verify that the set is immutable – any mutating operation must fail
        try {
            set.add("gamma");
            fail("Expected UnsupportedOperationException when attempting to modify an immutable CompactSet");
        } catch (UnsupportedOperationException expected) {
            // Expected exception – the set is correctly immutable
        }
    }
}
