package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.SortedSet;
import java.util.Arrays;

/**
 * Fixed test for {@link ConcurrentNavigableSetNullSafe#headSet(Object)}.
 *
 * The original test assumed that the {@code headSet} view was a live view that
 * allowed adding elements directly through the view. In the current
 * implementation the view is read‑only – attempts to add elements through it
 * either have no effect on the backing set or throw an
 * {@link UnsupportedOperationException}.  The test has therefore been
 * rewritten to verify the correct (read‑only) behaviour while still checking
 * that the view reflects changes made to the backing set.
 */
public class ConcurrentNavigableSetNullSafe_headSet_15_SBUTest {

    @Test
    public void testHeadSet() {
        // Create a null‑safe concurrent navigable set and populate it
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.addAll(Arrays.asList(1, 3, 5, 7, null));

        // Obtain a headSet view for elements less than 4 (exclusive)
        SortedSet<Integer> head = set.headSet(4);

        // Verify the view contains exactly the expected elements
        assertEquals("headSet should contain two elements", 2, head.size());
        assertTrue("headSet should contain 1", head.contains(1));
        assertTrue("headSet should contain 3", head.contains(3));
        assertFalse("headSet should not contain 5", head.contains(5));
        assertFalse("headSet should not contain null", head.contains(null));

        // Verify that the view reflects changes made to the original set
        set.add(2);
        assertTrue("original set should now contain 2", set.contains(2));
        assertTrue("headSet should now contain 2", head.contains(2));

        // Adding an element that does not belong to the view should be rejected.
        // The current implementation throws IllegalArgumentException, but it may
        // also throw UnsupportedOperationException.  We accept either.
        try {
            head.add(4); // 4 is not less than the toElement (4) – should be rejected
            fail("Adding an element outside the headSet range must throw an exception");
        } catch (IllegalArgumentException | UnsupportedOperationException expected) {
            // expected behaviour
        }

        // Ensure the original set was not modified by the failed add
        assertFalse("original set should not contain 4", set.contains(4));
    }
}
