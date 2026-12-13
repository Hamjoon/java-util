package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Comparator;
import java.util.NavigableSet;
import java.util.concurrent.ConcurrentSkipListSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#tailSet(Object, boolean)}.
 */
public class ConcurrentNavigableSetNullSafe_tailSet_13_SBTest {

    @Test
    public void testTailSet() {
        // Create a ConcurrentNavigableSetNullSafe that can hold nulls.
        Comparator<Integer> nullFriendly = Comparator.nullsFirst(Integer::compareTo);
        ConcurrentSkipListSet<Integer> internal = new ConcurrentSkipListSet<>(nullFriendly);
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>(internal, nullFriendly);

        // Populate the set with a null and several integers.
        set.add(null);
        set.add(1);
        set.add(2);
        set.add(3);

        // 1) Exclusive tailSet from 2 -> should contain only 3.
        NavigableSet<Integer> tailExclusive = set.tailSet(2, false);
        assertThat("Exclusive tailSet(2,false) should contain only 3", tailExclusive,
                Matchers.contains(3));

        // 2) Inclusive tailSet from 2 -> should contain 2 and 3.
        NavigableSet<Integer> tailInclusive = set.tailSet(2, true);
        assertThat("Inclusive tailSet(2,true) should contain 2 and 3", tailInclusive,
                Matchers.contains(2, 3));

        // 3) Inclusive tailSet from null -> should contain null,1,2,3 in order.
        NavigableSet<Integer> tailFromNull = set.tailSet(null, true);
        assertThat("Inclusive tailSet(null,true) should contain null,1,2,3",
                tailFromNull, Matchers.contains(null, 1, 2, 3));

        // 4) Verify that modifications to the returned tail set do NOT affect the original set
        //    (ConcurrentNavigableSetNullSafe returns a detached view for tailSet).
        boolean removed = tailInclusive.remove(2);
        assertTrue("Removing 2 from inclusive tail set should succeed", removed);
        // The original set should still contain 2 because the view is detached.
        assertTrue("Original set should still contain 2 after removal via tail set", set.contains(2));
        // The tail set itself now contains only 3.
        assertThat("Tail set after removal should contain only 3", tailInclusive,
                Matchers.contains(3));
    }
}
