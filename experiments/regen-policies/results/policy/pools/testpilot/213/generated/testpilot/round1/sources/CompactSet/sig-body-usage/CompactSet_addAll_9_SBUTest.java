package com.cedarsoftware.util;

import com.cedarsoftware.util.CompactSet;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Tests the {@link CompactSet#addAll(java.util.Collection)} implementation.
 */
public class CompactSet_addAll_9_SBUTest {

    @Test
    public void testAddAll() {
        // --------------------------------------------------------------------
        // 1. Adding a collection of distinct elements to an empty set
        // --------------------------------------------------------------------
        CompactSet<String> set = new CompactSet<>();
        List<String> firstBatch = Arrays.asList("alpha", "beta", "gamma", null);
        boolean changed = set.addAll(firstBatch);

        // addAll should report that the set was modified
        assertTrue("addAll should return true when elements are added", changed);
        // All distinct elements (including null) must be present exactly once
        assertThat(set, containsInAnyOrder("alpha", "beta", "gamma", null));
        assertEquals("Set size should match number of distinct elements", 4, set.size());

        // --------------------------------------------------------------------
        // 2. Adding a collection that contains duplicates and already‑present items
        // --------------------------------------------------------------------
        List<String> secondBatch = Arrays.asList("beta", "delta", "alpha", null, "epsilon");
        changed = set.addAll(secondBatch);

        // The set should be modified because "delta" and "epsilon" are new
        assertTrue("addAll should return true when at least one new element is added", changed);
        // Verify that the set now contains the union of both collections, without duplicates
        assertThat(set, containsInAnyOrder("alpha", "beta", "gamma", "delta", "epsilon", null));
        assertEquals("Set size should reflect unique elements only", 6, set.size());

        // --------------------------------------------------------------------
        // 3. Adding an empty collection – no modification expected
        // --------------------------------------------------------------------
        changed = set.addAll(Collections.emptyList());
        assertFalse("addAll should return false when the supplied collection is empty", changed);
        // The set must remain unchanged
        assertThat(set, containsInAnyOrder("alpha", "beta", "gamma", "delta", "epsilon", null));
        assertEquals("Set size must stay the same after adding an empty collection", 6, set.size());

        // --------------------------------------------------------------------
        // 4. Adding a collection whose elements are all already present
        // --------------------------------------------------------------------
        List<String> alreadyPresent = Arrays.asList("alpha", "beta", null);
        changed = set.addAll(alreadyPresent);
        assertFalse("addAll should return false when no new elements are added", changed);
        // Verify the set content is still the same
        assertThat(set, containsInAnyOrder("alpha", "beta", "gamma", "delta", "epsilon", null));
        assertEquals("Set size must stay unchanged when adding only existing elements", 6, set.size());
    }
}
