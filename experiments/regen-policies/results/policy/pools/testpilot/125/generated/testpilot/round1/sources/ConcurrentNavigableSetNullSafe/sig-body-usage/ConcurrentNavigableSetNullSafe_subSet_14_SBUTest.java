package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.SortedSet;
import java.util.Arrays;

/**
 * Tests the {@code subSet(E fromElement, E toElement)} method of
 * {@link ConcurrentNavigableSetNullSafe}.
 */
public class ConcurrentNavigableSetNullSafe_subSet_14_SBUTest {

    @Test
    public void testSubSet() {
        // Arrange: create a set that allows null and add a mixture of values.
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.addAll(Arrays.asList(1, 3, 5, 7, null));

        // Act: obtain a subset from 2 (inclusive) to 6 (exclusive).
        SortedSet<Integer> sub = set.subSet(2, 6);

        // Assert: the subset should contain exactly 3 and 5, in natural order.
        assertThat("Subset size should be 2", sub.size(), is(2));
        assertThat("Subset contents", sub, contains(3, 5));

        // The original set must still contain the null element.
        assertTrue("Original set should still contain null", set.contains(null));

        // The subset view must be live – adding a value that belongs to the range
        // should reflect in the original set.
        sub.add(4);
        assertTrue("Original set should now contain 4", set.contains(4));
        assertTrue("Subset should now contain 4", sub.contains(4));

        // Removing an element via the subset view must also remove it from the original set.
        sub.remove(3);
        assertFalse("Original set should no longer contain 3", set.contains(3));
        assertFalse("Subset should no longer contain 3", sub.contains(3));

        // Verify that the subset does not include elements outside its bounds,
        // especially the null element which is considered greater than any non‑null.
        assertFalse("Subset must not contain null", sub.contains(null));
        assertFalse("Subset must not contain 7 (outside upper bound)", sub.contains(7));
    }
}
