package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.SortedSet;
import java.util.Iterator;

public class ConcurrentNavigableSetNullSafe_subSet_14_SUTest {

    @Test
    public void testSubSet() {
        // Create a null‑safe concurrent navigable set and populate it
        ConcurrentNavigableSetNullSafe<Integer> set = new ConcurrentNavigableSetNullSafe<>();
        set.addAll(Arrays.asList(1, 3, 5, 7, null));

        // Obtain a subset view: inclusive lower bound, exclusive upper bound
        SortedSet<Integer> subset = set.subSet(2, 6);

        // ---- Verify the subset contains exactly the expected elements ----
        assertEquals("Subset should contain exactly two elements", 2, subset.size());
        assertTrue("Subset must contain 3", subset.contains(3));
        assertTrue("Subset must contain 5", subset.contains(5));
        assertFalse("Subset must not contain 1", subset.contains(1));
        assertFalse("Subset must not contain 7", subset.contains(7));
        assertFalse("Subset must not contain null", subset.contains(null));

        // ---- Verify that the subset is a live view of the original set ----
        // Removing an element via the subset removes it from the backing set
        assertTrue("Removal of 3 from subset should succeed", subset.remove(3));
        assertFalse("Original set should no longer contain 3", set.contains(3));

        // Adding an element within the range adds it to the backing set
        assertTrue("Adding 4 (within range) to subset should succeed", subset.add(4));
        assertTrue("Original set should now contain 4", set.contains(4));

        // Adding an element equal to the exclusive upper bound must fail
        try {
            subset.add(6);
            fail("Adding element equal to toElement (6) should throw IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            // expected behaviour
        }

        // Adding an element below the inclusive lower bound must fail
        try {
            subset.add(1);
            fail("Adding element below fromElement (2) should throw IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            // expected behaviour
        }

        // Null is never part of the subset even though the backing set holds it
        assertFalse("Subset must not contain null", subset.contains(null));

        // ---- Verify iterator order reflects the sorted nature of the view ----
        Iterator<Integer> it = subset.iterator();
        assertTrue("Iterator should have first element", it.hasNext());
        assertEquals("First element should be 4 after modifications", Integer.valueOf(4), it.next());
        assertTrue("Iterator should have second element", it.hasNext());
        assertEquals("Second element should be 5", Integer.valueOf(5), it.next());
        assertFalse("Iterator should be exhausted", it.hasNext());
    }
}
