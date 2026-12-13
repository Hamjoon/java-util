package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@code CompactSet.builder()} method and the resulting {@code Builder}
 * functionality.
 */
public class CompactSet_builder_18_SBTest {

    @Test
    public void testBuilder() {
        // --------------------------------------------------------------------
        // 1. Empty builder should produce a non‑null, empty CompactSet
        // --------------------------------------------------------------------
        CompactSet<String> emptySet = CompactSet.<String>builder().build();
        assertNotNull("Builder should not return null", emptySet);
        assertTrue("Empty set should report isEmpty()", emptySet.isEmpty());
        assertEquals("Empty set should have size 0", 0, emptySet.size());

        // --------------------------------------------------------------------
        // 2. Builder with added elements (including a duplicate) should produce
        //    a set that contains each distinct element exactly once.
        // --------------------------------------------------------------------
        CompactSet<String> set = CompactSet.<String>builder()
                .add("alpha")
                .add("beta")
                .add("alpha")   // duplicate – should be ignored
                .build();

        assertNotNull("Built set should not be null", set);
        assertEquals("Set should contain exactly 2 distinct elements", 2, set.size());
        assertTrue("Set should contain 'alpha'", set.contains("alpha"));
        assertTrue("Set should contain 'beta'", set.contains("beta"));
        assertFalse("Set should not contain 'gamma'", set.contains("gamma"));

        // Hamcrest matcher for a more expressive assertion
        assertThat("Set should contain exactly 'alpha' and 'beta' (any order)",
                set, Matchers.containsInAnyOrder("alpha", "beta"));
    }
}
