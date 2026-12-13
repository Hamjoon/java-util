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
 */
public class ConcurrentNavigableSetNullSafe_headSet_12_STest {

    @Test
    public void testHeadSet() {
        // Create a backing concurrent skip‑list set and wrap it with the null‑safe wrapper.
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>(
                new ConcurrentSkipListSet<>()
        );

        // Populate the set with a known ordering.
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
        // The returned view should be backed by the original set – removing an element
        // from the view must remove it from the original set.
        exclusiveHead.remove(2);
        assertFalse(set.contains(2));
        // Adding an element that belongs to the view should also be reflected in the original.
        exclusiveHead.add(0);
        assertTrue(set.contains(0));

        // --------------------------------------------------------------------
        // 2. Verify inclusive headSet (toElement = 3, inclusive = true)
        // --------------------------------------------------------------------
        NavigableSet<Integer> inclusiveHead = set.headSet(3, true);
        // Expected elements are those less than or equal to 3.
        // Note: element 2 was removed earlier, element 0 was added, so the expected set is {0,1,3}.
        assertThat(inclusiveHead, Matchers.containsInAnyOrder(0, 1, 3));

        // --------------------------------------------------------------------
        // 3. Verify behaviour when toElement is null – the contract of the
        //    null‑safe wrapper is to return an empty set rather than throwing NPE.
        // --------------------------------------------------------------------
        NavigableSet<Integer> nullHead = set.headSet(null, true);
        assertTrue("headSet(null, true) should be empty", nullHead.isEmpty());

        // --------------------------------------------------------------------
        // 4. Verify that the view is still live – adding via the original set
        //    appears in the headSet view when appropriate.
        // --------------------------------------------------------------------
        set.add(2); // re‑add a value that belongs to the exclusive headSet (0,1,2)
        assertTrue(exclusiveHead.contains(2));
        // The inclusive view should now contain the newly added element as well.
        assertTrue(inclusiveHead.contains(2));
    }
}
