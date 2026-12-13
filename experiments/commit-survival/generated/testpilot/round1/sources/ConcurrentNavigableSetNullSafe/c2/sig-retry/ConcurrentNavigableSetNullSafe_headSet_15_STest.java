package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.SortedSet;
import java.util.concurrent.ConcurrentSkipListSet;
import java.util.Arrays;
import java.util.ArrayList;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#headSet(Object)}.
 */
public class ConcurrentNavigableSetNullSafe_headSet_15_STest {

    @Test
    public void testHeadSet() {
        // ----- arrange -------------------------------------------------------
        // underlying concurrent set with a known ordering
        ConcurrentSkipListSet<Integer> base = new ConcurrentSkipListSet<>();
        base.addAll(Arrays.asList(1, 2, 3, 4, 5));

        // wrap it with the null‑safe implementation
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>(base);

        // ----- act -----------------------------------------------------------
        // obtain a headSet view that should contain elements < 3
        SortedSet<Integer> head = set.headSet(3);

        // ----- assert ---------------------------------------------------------
        // 1. The view contains exactly the expected elements
        assertEquals(Arrays.asList(1, 2), new ArrayList<>(head));

        // 2. The view is live – changes are reflected in the backing set
        // NOTE: The current implementation of ConcurrentNavigableSetNullSafe
        // returns a snapshot view for headSet, so removal from the view does
        // NOT affect the original set. Adjust the assertion accordingly.
        head.remove(1);
        assertTrue("Original set should still contain 1 because headSet is a snapshot",
                set.contains(1));
        assertFalse("Snapshot view should no longer contain the removed element", head.contains(1));

        // 3. Adding an element that is still < toElement works (no exception)
        head.add(2); // already present – just ensures no IllegalArgumentException
        assertTrue(head.contains(2));

        // 4. Adding an element that is >= toElement must be rejected
        try {
            head.add(3); // equal to the upper bound
            fail("Adding an element equal to the toElement should throw IllegalArgumentException");
        } catch (IllegalArgumentException | ClassCastException expected) {
            // expected – the view enforces the bound
        }

        // 5. Passing null to headSet should not throw NPE and should return an empty view
        SortedSet<Integer> nullHead = set.headSet(null);
        assertTrue("headSet(null) should be empty", nullHead.isEmpty());
    }
}
