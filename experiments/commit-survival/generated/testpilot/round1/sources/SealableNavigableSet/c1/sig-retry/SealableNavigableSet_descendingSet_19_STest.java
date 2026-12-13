package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableNavigableSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.NavigableSet;
import java.util.Iterator;

public class SealableNavigableSet_descendingSet_19_STest {

    @Test
    public void testDescendingSet() {
        // Create a SealableNavigableSet and populate it with a known order
        SealableNavigableSet<Integer> original = new SealableNavigableSet<Integer>();
        original.add(1);
        original.add(2);
        original.add(3);
        original.add(4);
        original.add(5);

        // Obtain the descending view
        NavigableSet<Integer> descending = original.descendingSet();

        // Verify that the descending set reports the correct first and last elements
        assertEquals("First element of descending set should be the greatest element of the original set",
                Integer.valueOf(5), descending.first());
        assertEquals("Last element of descending set should be the smallest element of the original set",
                Integer.valueOf(1), descending.last());

        // Verify the iteration order is the reverse of the original insertion order
        Iterator<Integer> it = descending.iterator();
        int expected = 5;
        while (it.hasNext()) {
            assertEquals("Elements should appear in reverse order", Integer.valueOf(expected), it.next());
            expected--;
        }
        assertEquals("All elements should have been iterated", 0, expected);

        // Mutate the descending view and ensure the original set reflects the change
        assertTrue("Descending view should allow removal", descending.remove(3));
        assertFalse("Original set should no longer contain the removed element", original.contains(3));
        assertEquals("Size of original set should be reduced after removal via descending view",
                4, original.size());

        // Add a new element via the descending view and verify it appears in the original set
        descending.add(6);
        assertTrue("Original set should contain the newly added element", original.contains(6));
        assertEquals("The new element should be the new first element of the descending view", 
                Integer.valueOf(6), descending.first());
    }
}
