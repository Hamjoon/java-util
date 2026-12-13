package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.HashSet;
import java.util.NavigableSet;
import java.util.Set;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#subSet(Object, boolean, Object, boolean)}.
 */
public class ConcurrentNavigableSetNullSafe_subSet_11_SUTest {

    @Test
    public void testSubSet() {
        // Arrange – create a set that contains a mixture of integers and a null element.
        NavigableSet<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.addAll(Arrays.asList(1, 3, 5, 7, null));

        // Act – exclusive bounds (2,6) – should return only the elements 3 and 5.
        NavigableSet<Integer> exclusive = set.subSet(2, false, 6, false);
        Set<Integer> expectedExclusive = new HashSet<>(Arrays.asList(3, 5));
        assertEquals("Exclusive subset (2,6) should contain 3 and 5",
                expectedExclusive, new HashSet<>(exclusive));

        // Act – inclusive bounds (3,7) – should return 3, 5 and 7.
        // (null is considered greater than any non‑null element, therefore it is *not* included
        // when the upper bound is 7, even if the bound is inclusive.)
        NavigableSet<Integer> inclusive = set.subSet(3, true, 7, true);
        Set<Integer> expectedInclusive = new HashSet<>(Arrays.asList(3, 5, 7));
        assertEquals("Inclusive subset (3,7) should contain 3,5,7",
                expectedInclusive, new HashSet<>(inclusive));

        // Additional sanity checks – the returned subsets must be views of the original set.
        // Removing an element from the subset must remove it from the original set.
        inclusive.remove(5);
        assertFalse("Element 5 should be removed from the original set via the subset view",
                set.contains(5));
        assertFalse("Element 5 should no longer be present in the inclusive subset",
                inclusive.contains(5));

        // Adding a new element through the subset view must be reflected in the original set.
        inclusive.add(6);
        assertTrue("Element 6 should be present in the original set after adding via subset view",
                set.contains(6));
        assertTrue("Element 6 should be present in the inclusive subset after addition",
                inclusive.contains(6));
    }
}
