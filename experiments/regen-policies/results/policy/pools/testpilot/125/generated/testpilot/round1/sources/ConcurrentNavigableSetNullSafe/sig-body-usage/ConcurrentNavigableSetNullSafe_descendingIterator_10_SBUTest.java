package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class ConcurrentNavigableSetNullSafe_descendingIterator_10_SBUTest {

    @Test
    public void testDescendingIterator() {
        // Create a null‑safe concurrent navigable set and populate it
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>();
        set.addAll(Arrays.asList("A", "B", "C", null));

        // Obtain the descending iterator and collect its elements
        Iterator<String> it = set.descendingIterator();
        List<String> actualOrder = new ArrayList<>();
        while (it.hasNext()) {
            actualOrder.add(it.next());
        }

        // Expected descending order: null first, then C, B, A
        List<String> expectedOrder = Arrays.asList(null, "C", "B", "A");
        assertEquals("Descending iterator should return elements in the correct order", expectedOrder, actualOrder);

        // Verify that the iterator's remove() works for the first element (null)
        it = set.descendingIterator();
        assertTrue("Iterator should have a first element", it.hasNext());
        assertNull("First element should be null", it.next());
        it.remove(); // remove the null entry

        // The set must no longer contain null
        assertFalse("Set should no longer contain null after removal", set.contains(null));

        // Verify the remaining elements are in descending order C, B, A
        List<String> afterRemoval = new ArrayList<>();
        for (String s : set.descendingSet()) {
            afterRemoval.add(s);
        }
        List<String> expectedAfterRemoval = Arrays.asList("C", "B", "A");
        assertEquals("After removing null, descending order should be C, B, A", expectedAfterRemoval, afterRemoval);
    }
}
