package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;

import java.util.Arrays;

import static org.junit.Assert.*;

public class CompactSet_builder_17_SBDTest {

    @Test
    public void testBuilder() {
        // Obtain a builder for a CompactSet of Strings
        CompactSet.Builder<String> builder = CompactSet.builder();

        // Add a few distinct elements using the builder's addAll method
        builder.addAll(Arrays.asList("alpha", "beta", "gamma"));

        // Build the CompactSet instance
        CompactSet<String> set = builder.build();

        // Basic sanity checks
        assertNotNull("The built set should not be null", set);
        assertTrue("The built instance should be a CompactSet", set instanceof CompactSet);

        // Verify that all added elements are present and the size matches
        assertEquals("Set should contain exactly three elements", 3, set.size());
        assertTrue("Set should contain 'alpha'", set.contains("alpha"));
        assertTrue("Set should contain 'beta'", set.contains("beta"));
        assertTrue("Set should contain 'gamma'", set.contains("gamma"));

        // Verify that a builder with no additions produces an empty CompactSet
        CompactSet<String> emptySet = CompactSet.<String>builder().build();
        assertNotNull("Empty set should not be null", emptySet);
        assertEquals("Empty set should have size 0", 0, emptySet.size());
    }
}
