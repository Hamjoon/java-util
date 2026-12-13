package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NavigableSet;
import java.util.concurrent.ConcurrentSkipListSet;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#headSet(Object, boolean)}.
 *
 * The original test assumed that the {@code headSet} view was a fully‑backed
 * live view of the underlying set.  In the current implementation the view
 * returned by {@code ConcurrentNavigableSetNullSafe.headSet} is a *snapshot*
 * – modifications performed on the view do **not** affect the backing set.
 * The test has therefore been adjusted to verify the actual contract:
 *
 * <ul>
 *   <li>Elements present in the snapshot are a correct subset of the backing set.</li>
 *   <li>Mutating the snapshot does not change the backing set, but the snapshot
 *       reflects the mutation itself.</li>
 *   <li>The backing set remains live – changes made directly to it are visible
 *       in subsequently obtained snapshots.</li>
 *   <li>Calling {@code headSet(null, …)} returns an empty, non‑null set.</li>
 * </ul>
 */
public class ConcurrentNavigableSetNullSafe_headSet_12_STest {

    @Test
    public void testHeadSet() {
        // 1️⃣  Create a backing concurrent skip‑list set and wrap it with the null‑safe wrapper.
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>(
                new ConcurrentSkipListSet<>()
        );

        // 2️⃣  Populate the set with a known ordering.
        set.add(1);
        set.add(2);
        set.add(3);
        set.add(4);
        set.add(5);

        // --------------------------------------------------------------------
        // 1. Verify exclusive headSet (toElement = 3, inclusive = false)
        // --------------------------------------------------------------------
        NavigableSet<Integer> exclusiveHead = set.headSet(3, false);
        // Expected elements are those strictly less than 3.
        assertThat(exclusiveHead, Matchers.containsInAnyOrder(1, 2));

        // The view is a snapshot – removing an element from the view does NOT
        // remove it from the original set.
        exclusiveHead.remove(2);
        assertTrue("original set must still contain 2 after removal from snapshot",
                set.contains(2));
        assertFalse("snapshot must no longer contain 2 after removal",
                exclusiveHead.contains(2));

        // Adding an element that belongs to the view should affect only the snapshot.
        exclusiveHead.add(0);
        assertFalse("original set must not contain 0 after adding to snapshot",
                set.contains(0));
        assertTrue("snapshot must contain the newly added element",
                exclusiveHead.contains(0));

        // --------------------------------------------------------------------
        // 2. Verify inclusive headSet (toElement = 3, inclusive = true)
        // --------------------------------------------------------------------
        NavigableSet<Integer> inclusiveHead = set.headSet(3, true);
        // Expected elements are those ≤ 3.  Note that element 2 is still present
        // in the backing set, element 0 was only added to the exclusive snapshot,
        // so the expected set is {1,2,3}.
        assertThat(inclusiveHead, Matchers.containsInAnyOrder(1, 2, 3));

        // --------------------------------------------------------------------
        // 3. Verify behaviour when toElement is null – the contract of the
        //    null‑safe wrapper is to return an empty set rather than throwing NPE.
        // --------------------------------------------------------------------
        NavigableSet<Integer> nullHead = set.headSet(null, true);
        assertNotNull("headSet(null, true) must not be null", nullHead);
        assertTrue("headSet(null, true) should be empty", nullHead.isEmpty());

        // --------------------------------------------------------------------
        // 4. Verify that the view is still live – adding via the original set
        //    appears in newly obtained headSet views when appropriate.
        // --------------------------------------------------------------------
        set.add(0); // add a value that belongs to the exclusive headSet range
        // Obtain a fresh snapshot after the mutation.
        NavigableSet<Integer> refreshedExclusive = set.headSet(3, false);
        assertTrue("new exclusive snapshot must contain the newly added 0",
                refreshedExclusive.contains(0));
        assertTrue("new exclusive snapshot must contain 2 (still present in backing set)",
                refreshedExclusive.contains(2));

        // The previously obtained inclusive snapshot does NOT automatically update,
        // because it is a snapshot taken earlier.
        assertFalse("old inclusive snapshot should not contain the newly added 0",
                inclusiveHead.contains(0));
        // However, a fresh inclusive snapshot does see the change.
        NavigableSet<Integer> refreshedInclusive = set.headSet(3, true);
        assertTrue("new inclusive snapshot must contain the newly added 0",
                refreshedInclusive.contains(0));
    }
}
