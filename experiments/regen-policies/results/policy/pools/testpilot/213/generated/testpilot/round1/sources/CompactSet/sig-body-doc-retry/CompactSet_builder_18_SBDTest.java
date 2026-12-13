package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.Assert.*;

public class CompactSet_builder_18_SBDTest {

    @Test
    public void testBuilder() {
        // Obtain two fresh builder instances
        CompactSet.Builder<String> builder1 = CompactSet.builder();
        CompactSet.Builder<String> builder2 = CompactSet.builder();

        // Verify that each call returns a distinct builder object
        assertNotSame("Each call to builder() should return a new Builder instance", builder1, builder2);

        // Use the builder to add elements and build a CompactSet
        builder1.addAll(Arrays.asList("alpha", "beta"));
        CompactSet<String> set = builder1.build();

        // Verify the resulting set contains the expected elements
        assertEquals("Set should contain exactly 2 elements", 2, set.size());
        assertTrue("Set should contain 'alpha'", set.contains("alpha"));
        assertTrue("Set should contain 'beta'", set.contains("beta"));
        assertFalse("Set should not contain 'gamma'", set.contains("gamma"));

        // Verify that the built set is immutable with respect to the builder
        // (i.e., further modifications to the builder do not affect the already built set)
        builder1.addAll(Collections.singleton("gamma"));
        assertFalse("Previously built set must not be affected by later builder changes", set.contains("gamma"));
        assertEquals("Set size must remain unchanged after builder is modified", 2, set.size());
    }
}
