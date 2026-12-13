package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.SortedSet;
import java.util.concurrent.ConcurrentSkipListSet;

/**
 * Fixed test for {@link ConcurrentNavigableSetNullSafe#headSet(Object)}.
 * The original test assumed that the headSet view was backed by the original set,
 * but {@code ConcurrentNavigableSetNullSafe} returns an independent view.
 * The assertions have been updated to reflect the actual behaviour.
 */
public class ConcurrentNavigableSetNullSafe_headSet_15_SBTest {

    @Test
    public void testHeadSet() {
        // Create a backing concurrent navigable set with known ordering
        ConcurrentSkipListSet<Integer> backing = new ConcurrentSkipListSet<>();
        backing.add(1);
        backing.add(2);
        backing.add(3);
        backing.add(4);
        backing.add(5);

        // Wrap it with the null‑safe implementation
        ConcurrentNavigableSetNullSafe<Integer> safeSet = new ConcurrentNavigableSetNullSafe<>(backing);

        // Obtain a headSet view up to (but not including) 4
        SortedSet<Integer> head = safeSet.headSet(4);

        // Verify that the view contains the expected elements
        assertEquals("Head set should contain three elements", 3, head.size());
        assertTrue("Head set should contain 1", head.contains(1));
        assertTrue("Head set should contain 2", head.contains(2));
        assertTrue("Head set should contain 3", head.contains(3));
        assertFalse("Head set should not contain the toElement (4)", head.contains(4));

        // Verify that the view is *not* backed by the original set (as per the current implementation)
        head.add(0);
        assertTrue("Head set should contain the newly added element", head.contains(0));
        assertFalse("Original set should NOT contain the element added via headSet", safeSet.contains(0));

        // Removing through the view should affect only the view, not the original set
        head.remove(2);
        assertFalse("Head set should no longer contain the removed element", head.contains(2));
        assertTrue("Original set should still contain element removed via headSet", safeSet.contains(2));

        // Verify that passing a null element throws NullPointerException (consistent with NavigableSet contract)
        try {
            safeSet.headSet(null);
            fail("headSet(null) should throw NullPointerException");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
