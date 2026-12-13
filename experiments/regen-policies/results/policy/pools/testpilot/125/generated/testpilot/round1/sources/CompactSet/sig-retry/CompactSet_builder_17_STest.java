package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;

import java.util.Arrays;

import static org.junit.Assert.*;

public class CompactSet_builder_17_STest {

    @Test
    public void testBuilder() {
        // Build a CompactSet with duplicate and distinct elements using the available builder API
        CompactSet<String> set = CompactSet.<String>builder()
                .addAll(Arrays.asList("alpha", "beta", "gamma", "alpha")) // duplicate – should be ignored
                .build();

        // Verify the set is a CompactSet instance
        assertTrue("Result should be a CompactSet", set instanceof CompactSet);

        // Verify size reflects unique elements only
        assertEquals("Set should contain 3 unique elements", 3, set.size());

        // Verify all expected elements are present
        assertTrue("Set should contain 'alpha'", set.contains("alpha"));
        assertTrue("Set should contain 'beta'", set.contains("beta"));
        assertTrue("Set should contain 'gamma'", set.contains("gamma"));

        // Verify iteration order matches insertion order (CompactSet preserves order)
        String[] expectedOrder = {"alpha", "beta", "gamma"};
        int idx = 0;
        for (String s : set) {
            assertEquals("Iteration order should follow insertion order", expectedOrder[idx++], s);
        }

        // Verify the set is immutable – attempts to modify should throw UnsupportedOperationException
        try {
            set.add("delta");
            fail("Expected UnsupportedOperationException when adding to an immutable CompactSet");
        } catch (UnsupportedOperationException expected) {
            // expected path
        }

        // Verify that the set does not contain the element that was not added
        assertFalse("Set should not contain 'delta'", set.contains("delta"));
    }
}
