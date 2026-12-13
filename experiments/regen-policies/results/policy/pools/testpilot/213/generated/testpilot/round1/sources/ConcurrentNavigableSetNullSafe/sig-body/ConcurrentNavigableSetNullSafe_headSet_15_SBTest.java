package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.SortedSet;
import java.util.concurrent.ConcurrentSkipListSet;

/**
 * Tests for {@link ConcurrentNavigableSetNullSafe#headSet(Object)}.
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

        // ----- verify that the view is live (changes in the backing set are reflected) -----
        base.add(0);
        assertTrue("headSet view should reflect newly added element 0", head.contains(0));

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
