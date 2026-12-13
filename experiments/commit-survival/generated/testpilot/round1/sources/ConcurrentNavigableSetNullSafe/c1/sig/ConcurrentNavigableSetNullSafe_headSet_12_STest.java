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
public class ConcurrentNavigableSetNullSafe_headSet_12_STest {

    @Test
    public void testHeadSet() {
        // Create a null‑safe concurrent navigable set and populate it.
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.add(1);
        set.add(2);
        set.add(3);
        set.add(4);
        set.add(5);

        // 1) Exclusive upper bound – should contain elements < 3.
        NavigableSet<Integer> exclusive = set.headSet(3, false);
        assertEquals("Exclusive headSet should have size 2", 2, exclusive.size());
        assertThat("Exclusive headSet contents", exclusive, Matchers.containsInAnyOrder(1, 2));

        // 2) Inclusive upper bound – should contain elements ≤ 3.
        NavigableSet<Integer> inclusive = set.headSet(3, true);
        assertEquals("Inclusive headSet should have size 3", 3, inclusive.size());
        assertThat("Inclusive headSet contents", inclusive, Matchers.containsInAnyOrder(1, 2, 3));

        // 3) Verify that the view is live – adding a new element that belongs to the view
        //    updates both the original set and the headSet view.
        set.add(0);
        assertTrue("Exclusive view should reflect newly added element", exclusive.contains(0));
        assertTrue("Inclusive view should reflect newly added element", inclusive.contains(0));

        // 4) Null upper bound – the implementation is null‑safe and should return an empty set
        //    rather than throwing a NullPointerException.
        NavigableSet<Integer> nullHead = set.headSet(null, true);
        assertNotNull("Null‑safe headSet should never be null", nullHead);
        assertTrue("Null‑safe headSet should be empty", nullHead.isEmpty());
    }
}
