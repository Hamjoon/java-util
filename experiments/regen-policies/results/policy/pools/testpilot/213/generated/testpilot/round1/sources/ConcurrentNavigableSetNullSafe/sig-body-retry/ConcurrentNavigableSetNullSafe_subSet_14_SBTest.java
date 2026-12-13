package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.SortedSet;
import java.util.concurrent.ConcurrentSkipListSet;

public class ConcurrentNavigableSetNullSafe_subSet_14_SBTest {

    @Test
    public void testSubSet() {
        // Create a backing concurrent navigable set with known ordering
        ConcurrentSkipListSet<Integer> backing = new ConcurrentSkipListSet<>();
        for (int i = 1; i <= 10; i++) {
            backing.add(i);
        }

        // Wrap it with the null‑safe implementation
        ConcurrentNavigableSetNullSafe<Integer> safeSet = new ConcurrentNavigableSetNullSafe<>(backing);

        // Obtain a subset view from 3 (inclusive) to 7 (exclusive)
        SortedSet<Integer> sub = safeSet.subSet(3, 7);

        // Verify the subset contains exactly the expected elements
        assertEquals("Subset size should be 4 (3,4,5,6)", 4, sub.size());
        assertTrue("Subset should contain 3", sub.contains(3));
        assertTrue("Subset should contain 4", sub.contains(4));
        assertTrue("Subset should contain 5", sub.contains(5));
        assertTrue("Subset should contain 6", sub.contains(6));
        assertFalse("Subset should not contain 7", sub.contains(7));
        assertFalse("Subset should not contain 2", sub.contains(2));

        // Verify ordering – first should be 3, last should be 6
        assertEquals("First element of subset should be 3", Integer.valueOf(3), sub.first());
        assertEquals("Last element of subset should be 6", Integer.valueOf(6), sub.last());

        // Mutate the original set and ensure the view reflects the change
        safeSet.add(2);   // outside the range – should not appear in subset
        safeSet.add(7);   // boundary element – exclusive, should not appear
        safeSet.add(5);   // already present – no effect
        assertFalse("Adding 2 should not affect subset", sub.contains(2));
        assertFalse("Adding 7 should not affect subset", sub.contains(7));
        assertTrue("Existing element 5 should still be present", sub.contains(5));

        // Remove an element via the subset view and verify it disappears from the backing set
        assertTrue("Removing 4 via subset should succeed", sub.remove(4));
        assertFalse("Element 4 should no longer be in the subset", sub.contains(4));
        assertFalse("Element 4 should no longer be in the backing set", safeSet.contains(4));

        // Add an element via the subset view and verify bounds are respected
        // Adding an element that is already present should return false (no change)
        assertFalse("Adding 3 (already present) via subset should return false (no change)", sub.add(3));
        try {
            sub.add(7); // 7 is the exclusive upper bound – should throw IllegalArgumentException
            fail("Adding element equal to exclusive upper bound should throw IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            // expected behaviour
        }

        // Finally, ensure the subset view still reports correct size after modifications
        assertEquals("Subset size should now be 3 (3,5,6)", 3, sub.size());
    }
}
