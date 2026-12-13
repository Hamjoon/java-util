package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.util.concurrent.ConcurrentSkipListSet;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#subSet(Object, boolean, Object, boolean)}.
 */
public class ConcurrentNavigableSetNullSafe_subSet_11_STest {

    @Test
    public void testSubSet() {
        // --------------------------------------------------------------------
        // Setup a base concurrent navigable set with known ordering.
        // --------------------------------------------------------------------
        NavigableSet<Integer> base = new ConcurrentSkipListSet<>();
        base.addAll(Arrays.asList(1, 2, 3, 4, 5));

        // Wrap the base set with the null‑safe implementation.
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>(base);

        // --------------------------------------------------------------------
        // 1. Normal bounded subset – both bounds non‑null, mixed inclusivity.
        //    Expected elements: 2 (inclusive) and 3 (exclusive upper bound 4).
        // --------------------------------------------------------------------
        NavigableSet<Integer> subset1 = set.subSet(2, true, 4, false);
        assertEquals("Subset with from=2 (incl) to=4 (excl) should contain 2 and 3",
                new TreeSet<>(Arrays.asList(2, 3)),
                new TreeSet<>(subset1));

        // --------------------------------------------------------------------
        // 2. Null lower bound – should behave as if the set starts from the first element.
        //    fromElement = null, toElement = 3 (inclusive). Expected: 1,2,3.
        // --------------------------------------------------------------------
        // The null‑safe wrapper expects the inclusive flag to be true when the bound is null.
        NavigableSet<Integer> subset2 = set.subSet(null, true, 3, true);
        assertEquals("Subset with null lower bound to 3 (incl) should contain 1,2,3",
                new TreeSet<>(Arrays.asList(1, 2, 3)),
                new TreeSet<>(subset2));

        // --------------------------------------------------------------------
        // 3. Null upper bound – should behave as if the set ends at the last element.
        //    fromElement = 3 (exclusive), toElement = null. Expected: 4,5.
        // --------------------------------------------------------------------
        // The null‑safe wrapper expects the inclusive flag to be true when the upper bound is null.
        NavigableSet<Integer> subset3 = set.subSet(3, false, null, true);
        assertEquals("Subset from 3 (excl) to null upper bound should contain 4,5",
                new TreeSet<>(Arrays.asList(4, 5)),
                new TreeSet<>(subset3));

        // --------------------------------------------------------------------
        // 4. Both bounds null – should return a view of the whole set.
        // --------------------------------------------------------------------
        // When both bounds are null, both inclusivity flags must be true.
        NavigableSet<Integer> subset4 = set.subSet(null, true, null, true);
        assertThat("Subset with both bounds null should contain all original elements",
                subset4,
                Matchers.containsInAnyOrder(1, 2, 3, 4, 5));

        // --------------------------------------------------------------------
        // 5. Verify that modifications to the subset affect the original set
        //    (standard NavigableSet view semantics).
        // --------------------------------------------------------------------
        subset1.remove(2);
        assertFalse("Removing 2 from subset1 must remove it from the underlying set",
                set.contains(2));
        assertFalse("Subset1 should no longer contain 2 after removal",
                subset1.contains(2));
        // Restore for cleanliness
        set.add(2);
        assertTrue("Restoring 2 should make it visible again in both set and subset",
                set.contains(2) && subset1.contains(2));
    }
}
