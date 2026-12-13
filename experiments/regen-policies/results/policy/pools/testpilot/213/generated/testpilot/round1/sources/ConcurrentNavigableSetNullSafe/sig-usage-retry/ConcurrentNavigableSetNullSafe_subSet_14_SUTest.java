package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Arrays;
import java.util.SortedSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#subSet(Object, Object)} and the
 * {@link ConcurrentNavigableSetNullSafe#subSet(Object, boolean, Object, boolean)} overload.
 */
public class ConcurrentNavigableSetNullSafe_subSet_14_SUTest {

    @Test
    public void testSubSet() {
        // Arrange: create a set that contains null and several integers
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.addAll(Arrays.asList(1, 3, 5, 7, null));

        // Act & Assert 1: normal subset (inclusive lower, exclusive upper)
        SortedSet<Integer> subset = set.subSet(2, 6);
        assertEquals("Subset should contain exactly two elements", 2, subset.size());
        assertTrue("Subset should contain 3", subset.contains(3));
        assertTrue("Subset should contain 5", subset.contains(5));

        // Act & Assert 2: subset with a null lower bound (null is treated as the lowest element)
        // Use the four‑argument overload that allows us to specify inclusivity; this overload
        // correctly handles a null lower bound.
        SortedSet<Integer> nullLowerSubset = set.subSet(null, true, 5, false);
        assertEquals("Null‑lower subset should contain three elements", 3, nullLowerSubset.size());
        assertThat("Null‑lower subset should contain null, 1 and 3",
                nullLowerSubset, Matchers.containsInAnyOrder(null, 1, 3));

        // Act & Assert 3: the returned subset is a live view of the original set
        subset.add(4); // 4 lies within the [2,6) range
        assertTrue("Original set should now contain the newly added element 4", set.contains(4));
        assertTrue("Subset view should reflect the newly added element 4", subset.contains(4));

        // Act & Assert 4: illegal argument when fromElement > toElement
        try {
            set.subSet(6, 2);
            fail("Expected IllegalArgumentException when fromElement > toElement");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
