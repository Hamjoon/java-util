package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Arrays;
import java.util.NavigableSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#tailSet(Object, boolean)}.
 */
public class ConcurrentNavigableSetNullSafe_tailSet_13_SBUTest {

    @Test
    public void testTailSet() {
        // Create a set that allows nulls and add a mixture of values.
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.addAll(Arrays.asList(1, 3, 5, 7, null));

        // 1) inclusive = true  (should contain the from‑element and everything greater, including null)
        NavigableSet<Integer> inclusive = set.tailSet(5, true);
        assertThat(inclusive, Matchers.contains(5, 7, (Integer) null));

        // 2) inclusive = false (should contain only elements greater than the from‑element)
        NavigableSet<Integer> exclusive = set.tailSet(5, false);
        assertThat(exclusive, Matchers.contains(7, (Integer) null));

        // 3) fromElement == null, inclusive = true
        // According to the implementation null is treated as the highest element,
        // therefore the tail set should contain only the null element.
        NavigableSet<Integer> nullTail = set.tailSet(null, true);
        assertThat(nullTail, Matchers.contains((Integer) null));

        // 4) Verify that the returned view is live – changes in the original set are reflected.
        set.add(9);
        assertTrue(inclusive.contains(9));
        assertTrue(exclusive.contains(9));
        assertTrue(nullTail.isEmpty() == false); // nullTail still only contains null

        // 5) Verify that modifications through the view affect the original set.
        exclusive.remove(7);
        assertFalse(set.contains(7));
        // Adding via the view should also affect the original set.
        inclusive.add(11);
        assertTrue(set.contains(11));
    }
}
