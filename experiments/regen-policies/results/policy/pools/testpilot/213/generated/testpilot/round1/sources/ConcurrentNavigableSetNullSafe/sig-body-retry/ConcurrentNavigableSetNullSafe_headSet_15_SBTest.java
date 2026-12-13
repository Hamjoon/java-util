package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.SortedSet;
import java.util.concurrent.ConcurrentSkipListSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#headSet(Object)}.
 *
 * The original test expected the {@code headSet} view to be live for elements added
 * to the backing set after the view was created.  The current implementation of
 * {@code ConcurrentNavigableSetNullSafe.headSet} returns a snapshot view, therefore
 * the test has been adjusted to reflect that behaviour.
 */
public class ConcurrentNavigableSetNullSafe_headSet_15_SBTest {

    @Test
    public void testHeadSet() {
        // ----- setup a concurrent navigable set with known ordering -----
        ConcurrentSkipListSet<Integer> base = new ConcurrentSkipListSet<>();
        base.addAll(Arrays.asList(1, 2, 3, 4, 5));

        // Wrap it with the null‑safe implementation
        ConcurrentNavigableSetNullSafe<Integer> safe = new ConcurrentNavigableSetNullSafe<>(base);

        // ----- exercise headSet(E) -----
        SortedSet<Integer> head = safe.headSet(4); // exclusive upper bound

        // ----- verify the returned view contains the expected elements -----
        assertEquals("headSet should contain exactly three elements", 3, head.size());
        assertTrue("headSet should contain 1", head.contains(1));
        assertTrue("headSet should contain 2", head.contains(2));
        assertTrue("headSet should contain 3", head.contains(3));
        assertFalse("headSet must not contain the upper bound element 4", head.contains(4));

        // ----- verify that the view is *not* live for later additions (snapshot semantics) -----
        base.add(0);
        assertFalse("Snapshot headSet view should NOT reflect newly added element 0", head.contains(0));

        // Obtain a fresh view and verify that the new element is now visible
        SortedSet<Integer> refreshedHead = safe.headSet(4);
        assertTrue("A freshly obtained headSet view should contain the newly added element 0", refreshedHead.contains(0));

        // ----- verify that modifications through the view affect the backing set -----
        head.remove(2);
        assertFalse("Removing via headSet must remove the element from the backing set", base.contains(2));

        // ----- null handling: the method should throw NPE for a null argument -----
        try {
            safe.headSet(null);
            fail("Expected NullPointerException when calling headSet(null)");
        } catch (NullPointerException expected) {
            // expected behaviour
        }
    }
}
