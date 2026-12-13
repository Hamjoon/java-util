package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentNavigableSetNullSafe;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Iterator;
import java.util.List;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.concurrent.ConcurrentSkipListSet;

public class ConcurrentNavigableSetNullSafe_descendingIterator_10_SBTest {

    @Test
    public void testDescendingIterator() {
        // Create a ConcurrentNavigableSetNullSafe backed by a ConcurrentSkipListSet
        ConcurrentNavigableSetNullSafe<String> set = new ConcurrentNavigableSetNullSafe<>(new ConcurrentSkipListSet<>());

        // Populate the set with distinct elements and a null value
        set.add("a");
        set.add("b");
        set.add("c");
        set.add(null);

        // Obtain the descending iterator
        Iterator<String> it = set.descendingIterator();

        // Verify that hasNext works before any iteration
        assertTrue("Iterator should have a next element", it.hasNext());

        // Collect elements in the order returned by the descending iterator
        List<String> descending = new ArrayList<>();
        while (it.hasNext()) {
            descending.add(it.next());
        }

        // Expected order: null, c, b, a
        // (ConcurrentNavigableSetNullSafe treats null as the greatest element for descending iteration)
        List<String> expected = Arrays.asList(null, "c", "b", "a");
        assertEquals("Elements should be returned in descending order, including null", expected, descending);

        // Verify that remove works on the iterator
        // Re‑obtain the iterator to test removal of the first element (null)
        it = set.descendingIterator();
        assertEquals("First element from descending iterator should be null", null, it.next());
        it.remove(); // remove null
        assertFalse("Set should no longer contain null after removal via iterator", set.contains(null));

        // Ensure the remaining elements are still present
        assertTrue(set.contains("a"));
        assertTrue(set.contains("b"));
        assertTrue(set.contains("c"));
    }
}
