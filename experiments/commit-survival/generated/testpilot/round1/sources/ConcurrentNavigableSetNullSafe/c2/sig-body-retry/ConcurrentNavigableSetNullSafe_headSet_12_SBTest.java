package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.NavigableSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#headSet(Object, boolean)}.
 */
public class ConcurrentNavigableSetNullSafe_headSet_12_SBTest {

    @Test
    public void testHeadSet() {
        // --------------------------------------------------------------------
        // 1. Build a set containing null and a few integer values.
        // --------------------------------------------------------------------
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.add(null);
        set.add(1);
        set.add(2);
        set.add(3);

        // --------------------------------------------------------------------
        // 2. headSet(toElement, false) – exclusive upper bound.
        //    Expect all elements that are strictly less than 2.
        // --------------------------------------------------------------------
        NavigableSet<Integer> headExclusive = set.headSet(2, false);
        // The natural ordering (null < 1 < 2 < 3) means we should see null and 1.
        assertThat(headExclusive, Matchers.contains((Integer) null, 1));

        // --------------------------------------------------------------------
        // 3. headSet(toElement, true) – inclusive upper bound.
        //    Expect all elements that are less than or equal to 2.
        // --------------------------------------------------------------------
        NavigableSet<Integer> headInclusive = set.headSet(2, true);
        assertThat(headInclusive, Matchers.contains((Integer) null, 1, 2));

        // --------------------------------------------------------------------
        // 4. Mutations on the returned head set must be reflected in the
        //    original set (the wrapper returns a live view).
        // --------------------------------------------------------------------
        headExclusive.remove(null);
        assertFalse("Original set should no longer contain null after removal via head set",
                set.contains(null));

        // --------------------------------------------------------------------
        // 5. Verify that a headSet with a null upper bound works correctly.
        //    The only element that can be <= null is null itself.
        // --------------------------------------------------------------------
        ConcurrentNavigableSetNullSafe<Integer> setWithNullOnly = new ConcurrentNavigableSetNullSafe<>();
        setWithNullOnly.add(null);
        setWithNullOnly.add(5);
        NavigableSet<Integer> nullHead = setWithNullOnly.headSet(null, true);
        assertThat(nullHead, Matchers.contains((Integer) null));

        // --------------------------------------------------------------------
        // 6. Ensure the original set still contains the expected remaining elements.
        // --------------------------------------------------------------------
        assertThat(set, Matchers.contains(1, 2, 3));
    }
}
