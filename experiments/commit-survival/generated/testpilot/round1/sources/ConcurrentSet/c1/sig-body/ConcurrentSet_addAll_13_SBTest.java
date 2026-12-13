package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link ConcurrentSet#addAll(java.util.Collection)}.
 */
public class ConcurrentSet_addAll_13_SBTest {

    @Test
    public void testAddAll() {
        // Create a set with a couple of initial elements.
        ConcurrentSet<Integer> set = new ConcurrentSet<>();
        set.add(1);
        set.add(2);

        // Prepare a collection that contains both a duplicate and new elements.
        List<Integer> mixed = new ArrayList<>();
        mixed.add(2); // duplicate – already in the set
        mixed.add(3); // new
        mixed.add(4); // new

        // addAll should return true because at least one new element (3,4) is added.
        boolean firstResult = set.addAll(mixed);
        assertTrue("addAll should return true when new elements are added", firstResult);
        // Verify that the set now contains exactly the expected elements.
        assertThat(set, Matchers.containsInAnyOrder(1, 2, 3, 4));

        // Call addAll again with a collection that only contains elements already present.
        List<Integer> duplicatesOnly = Arrays.asList(1, 2, 3, 4);
        boolean secondResult = set.addAll(duplicatesOnly);
        assertFalse("addAll should return false when no new elements are added", secondResult);
        // The set should remain unchanged.
        assertThat(set, Matchers.containsInAnyOrder(1, 2, 3, 4));

        // Finally, verify the behavior with an empty collection.
        boolean thirdResult = set.addAll(Collections.emptyList());
        assertFalse("addAll should return false for an empty collection", thirdResult);
        // The set should still contain the same elements.
        assertThat(set, Matchers.containsInAnyOrder(1, 2, 3, 4));
    }
}
