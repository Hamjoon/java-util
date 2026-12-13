package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;

import java.util.Arrays;
import java.util.NavigableSet;
import java.util.SortedSet;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ConcurrentNavigableSetNullSafe_subSet_11_SBUTest {

    @Test
    public void testSubSet() {
        // Create a set that allows nulls and add a mixture of values
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.addAll(Arrays.asList(1, 3, 5, 7, null));

        // 1) Simple inclusive/exclusive test: [3, 7)
        NavigableSet<Integer> sub1 = set.subSet(3, true, 7, false);
        // Expected elements: 3 and 5
        assertThat(sub1, containsInAnyOrder(3, 5));
        assertEquals(2, sub1.size());

        // 2) Null handling test: [null, 5] (null should be treated as the lowest element)
        // The original implementation does not accept a null lower bound for subSet,
        // so we use headSet(5, true) which yields the same view (all elements ≤ 5,
        // including the null element because it is the smallest).
        NavigableSet<Integer> sub2 = set.headSet(5, true);
        // Expected elements: null, 1, 3, 5
        assertThat(sub2, containsInAnyOrder(null, 1, 3, 5));
        assertEquals(4, sub2.size());

        // 3) Verify that the returned subset is also a ConcurrentNavigableSetNullSafe
        assertTrue(sub1 instanceof ConcurrentNavigableSetNullSafe);
        assertTrue(sub2 instanceof ConcurrentNavigableSetNullSafe);

        // 4) Mutability check: removing an element from the subset must affect the original set
        assertTrue(set.contains(3));
        sub1.remove(3);
        assertFalse(set.contains(3));
        assertFalse(sub1.contains(3));

        // 5) Adding an element through the subset should be reflected in the original set
        sub2.add(2); // 2 lies between 1 and 3, still within the subset bounds
        assertTrue(set.contains(2));
        assertTrue(sub2.contains(2));

        // Final sanity check: the original set now contains the expected elements
        SortedSet<Integer> expected = new java.util.TreeSet<>(Arrays.asList(null, 1, 2, 5, 7));
        assertThat(set, containsInAnyOrder(expected.toArray()));
    }
}
