package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Set;

public class CollectionUtilities_setOf_5_SBDTest {

    @Test
    public void testSetOf() {
        // 1. Null argument should yield an empty, unmodifiable set
        Set<String> nullSet = CollectionUtilities.setOf((String[]) null);
        assertNotNull("Result should never be null", nullSet);
        assertTrue("Null input should produce an empty set", nullSet.isEmpty());
        try {
            nullSet.add("x");
            fail("Set returned for null input must be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // 2. Empty array should also yield an empty, unmodifiable set
        Set<Integer> emptySet = CollectionUtilities.setOf(new Integer[0]);
        assertNotNull(emptySet);
        assertTrue(emptySet.isEmpty());
        try {
            emptySet.add(1);
            fail("Empty set must be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // 3. Normal array with distinct elements – order must be preserved
        String[] items = {"alpha", "beta", "gamma"};
        Set<String> normalSet = CollectionUtilities.setOf(items);
        assertEquals("Set should contain exactly three elements", 3, normalSet.size());
        assertThat("Elements must appear in insertion order",
                normalSet, Matchers.contains("alpha", "beta", "gamma"));

        // 4. Array containing duplicates – duplicates are removed, order of first occurrence kept
        String[] dupItems = {"one", "two", "one", "three", "two"};
        Set<String> dupSet = CollectionUtilities.setOf(dupItems);
        assertEquals("Duplicates should be eliminated", 3, dupSet.size());
        assertThat("Order should reflect first occurrence of each element",
                dupSet, Matchers.contains("one", "two", "three"));

        // 5. Verify the returned set is unmodifiable for a non‑empty case
        try {
            normalSet.remove("alpha");
            fail("Returned set must be unmodifiable");
        } catch (UnsupportedOperationException expected) {
            // expected
        }
    }
}
