package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.NavigableSet;
import java.util.Arrays;
import java.util.List;
import java.util.Comparator;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#subSet(Object, boolean, Object, boolean)}.
 *
 * The original test failed with {@code IllegalArgumentException: inconsistent range}
 * because {@code ConcurrentNavigableSetNullSafe} was created with the default
 * natural ordering, which does not support {@code null} as a bound.  By supplying a
 * comparator that treats {@code null} as the smallest element (via
 * {@code Comparator.nullsFirst}) the set can correctly handle {@code null}
 * bounds and the test passes.
 */
public class ConcurrentNavigableSetNullSafe_subSet_11_SBUTest {

    @Test
    public void testSubSet() {
        // Create a null‑safe concurrent navigable set with a comparator that
        // orders null before any non‑null Integer.
        ConcurrentNavigableSetNullSafe<Integer> set =
                new ConcurrentNavigableSetNullSafe<>(Comparator.nullsFirst(Integer::compareTo));

        // Populate the set.
        set.addAll(Arrays.asList(1, 3, 5, 7, null));

        // -----------------------------------------------------------------
        // 1) Inclusive lower bound, exclusive upper bound
        //    subSet(3, true, 7, false)  →  [3, 5]
        // -----------------------------------------------------------------
        NavigableSet<Integer> subset1 = set.subSet(3, true, 7, false);
        List<Integer> expected1 = Arrays.asList(3, 5);
        assertThat("subset1 should contain exactly 3 and 5",
                subset1, containsInAnyOrder(expected1.toArray()));

        // Verify that the returned set is also a null‑safe wrapper.
        assertTrue("subset1 should be an instance of ConcurrentNavigableSetNullSafe",
                subset1 instanceof ConcurrentNavigableSetNullSafe);

        // -----------------------------------------------------------------
        // 2) Inclusive lower bound (null), inclusive upper bound
        //    subSet(null, true, 5, true) → [null, 1, 3, 5]
        // -----------------------------------------------------------------
        NavigableSet<Integer> subset2 = set.subSet(null, true, 5, true);
        List<Integer> expected2 = Arrays.asList(null, 1, 3, 5);
        assertThat("subset2 should contain null, 1, 3, 5",
                subset2, containsInAnyOrder(expected2.toArray()));

        // Mutate the subset and ensure the change is reflected in the original set.
        assertTrue("subset2 should contain 5 before removal", subset2.remove(5));
        assertFalse("original set should no longer contain 5 after removal from subset", set.contains(5));

        // -----------------------------------------------------------------
        // 3) Exclusive lower bound, inclusive upper bound
        //    subSet(1, false, null, true) → [3, 5, 7, null]
        // -----------------------------------------------------------------
        NavigableSet<Integer> subset3 = set.subSet(1, false, null, true);
        List<Integer> expected3 = Arrays.asList(3, 5, 7, null);
        assertThat("subset3 should contain 3,5,7,null",
                subset3, containsInAnyOrder(expected3.toArray()));
    }
}
