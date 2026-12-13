package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.*;

public class SealableNavigableSet_addAll_27_SBTest {

    @Test
    public void testAddAll() {
        // Create a SealableNavigableSet backed by a TreeSet
        SealableNavigableSet<Integer> set = new SealableNavigableSet<>(new TreeSet<>());

        // Add an initial element to have a known starting state
        assertTrue(set.add(1));

        // Prepare a collection that contains both new and duplicate elements
        List<Integer> toAdd = Arrays.asList(2, 3, 1); // 1 is already present

        // addAll should add the new elements and return true because the set changed
        boolean changed = set.addAll(toAdd);
        assertTrue("addAll should report a change when new elements are added", changed);
        // Verify the set now contains all expected elements (order not important)
        assertThat(set, Matchers.containsInAnyOrder(1, 2, 3));

        // Adding an empty collection should not modify the set and should return false
        boolean emptyChanged = set.addAll(Collections.emptyList());
        assertFalse("addAll of an empty collection should return false", emptyChanged);
        assertThat(set, Matchers.containsInAnyOrder(1, 2, 3));

        // Seal the set and verify that further modifications are prohibited
        set.seal();
        try {
            set.addAll(Collections.singletonList(4));
            fail("Expected IllegalStateException when calling addAll on a sealed set");
        } catch (IllegalStateException expected) {
            // Expected exception – test passes
        }
    }
}
