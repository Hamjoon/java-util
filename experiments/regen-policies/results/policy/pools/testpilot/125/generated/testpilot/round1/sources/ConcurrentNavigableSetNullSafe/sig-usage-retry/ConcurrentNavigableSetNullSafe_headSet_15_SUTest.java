package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Iterator;
import java.util.SortedSet;

/**
 * Tests the {@code headSet(E)} method of {@link ConcurrentNavigableSetNullSafe}.
 *
 * The original implementation of {@code headSet} returns a snapshot view that is not
 * backed by the original set. Therefore this test verifies the contents of the
 * returned view without expecting modifications to propagate back to the source set.
 */
public class ConcurrentNavigableSetNullSafe_headSet_15_SUTest {

    @Test
    public void testHeadSet() {
        // Create a null‑safe navigable set and populate it with a mixture of values and a null.
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.addAll(Arrays.asList(1, 3, 5, 7, null));

        // Obtain a headSet view for elements strictly less than 4.
        SortedSet<Integer> head = set.headSet(4);

        // The view should contain exactly the elements 1 and 3.
        assertEquals("headSet should contain exactly two elements", 2, head.size());
        assertTrue("headSet should contain 1", head.contains(1));
        assertTrue("headSet should contain 3", head.contains(3));
        assertFalse("headSet should not contain 5", head.contains(5));
        assertFalse("headSet should not contain null", head.contains(null));

        // Removing an element from the view does NOT affect the original set (snapshot semantics).
        head.remove(1);
        assertTrue("Original set should still contain 1 after removal from headSet", set.contains(1));
        assertFalse("headSet should no longer contain 1 after removal", head.contains(1));
        assertEquals("headSet size should now be 1", 1, head.size());

        // Adding an element that satisfies the headSet bound should affect only the view.
        head.add(2);
        assertFalse("Original set should not contain 2 after adding via headSet", set.contains(2));
        assertTrue("headSet should contain the newly added element 2", head.contains(2));
        assertEquals("headSet size should now be 2", 2, head.size());

        // Verify the ordering of the headSet view.
        Iterator<Integer> it = head.iterator();
        assertEquals("First element in headSet should be 2", Integer.valueOf(2), it.next());
        assertEquals("Second element in headSet should be 3", Integer.valueOf(3), it.next());
        assertFalse("headSet should contain exactly two elements after modifications", it.hasNext());
    }
}
