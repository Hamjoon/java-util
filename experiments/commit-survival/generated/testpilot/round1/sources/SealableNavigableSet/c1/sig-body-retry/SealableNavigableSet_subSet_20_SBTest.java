package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.SortedSet;
import java.util.Arrays;

/**
 * Tests for {@link SealableNavigableSet#subSet(Object, Object)}.
 */
public class SealableNavigableSet_subSet_20_SBTest {

    @Test
    public void testSubSet() {
        // Create a SealableNavigableSet and populate it with a known ordered collection.
        SealableNavigableSet<Integer> set = new SealableNavigableSet<Integer>();
        set.addAll(Arrays.asList(1, 2, 3, 4, 5));

        // Obtain a subset view from 2 (inclusive) to 4 (exclusive).
        SortedSet<Integer> sub = set.subSet(2, 4);

        // The subset should contain exactly 2 and 3.
        assertEquals("Subset size should be 2", 2, sub.size());
        assertThat("Subset contents", sub, Matchers.containsInAnyOrder(2, 3));

        // Verify that the subset is a live view: adding an element within the bounds
        // updates both the subset and the original set.
        sub.add(2); // already present – no change, but should not throw.
        assertTrue("Original set must still contain 2", set.contains(2));
        assertTrue("Subset must still contain 2", sub.contains(2));

        // Adding an element that equals the upper bound (4) must be rejected,
        // because the upper bound is exclusive.
        try {
            sub.add(4);
            fail("Adding element equal to the exclusive upper bound should throw IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            // Expected behaviour.
        }

        // Adding a new element within the range (e.g., 3) should succeed and be reflected in the original set.
        sub.add(3); // already present – no change, but allowed.
        assertTrue("Original set must still contain 3", set.contains(3));

        // Removing an element via the subset view must also remove it from the original set.
        sub.remove(2);
        assertFalse("Original set must no longer contain 2 after removal via subset", set.contains(2));
        assertFalse("Subset must no longer contain 2 after removal", sub.contains(2));

        // Finally, ensure the original set still contains the elements outside the subset bounds.
        assertTrue("Original set must still contain 1 (outside subset)", set.contains(1));
        assertTrue("Original set must still contain 4 (outside subset)", set.contains(4));
        assertTrue("Original set must still contain 5 (outside subset)", set.contains(5));
    }
}
