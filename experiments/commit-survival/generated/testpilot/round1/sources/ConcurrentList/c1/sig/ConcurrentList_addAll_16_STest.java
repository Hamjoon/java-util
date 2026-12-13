package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class ConcurrentList_addAll_16_STest {

    @Test
    public void testAddAll() {
        // Prepare a ConcurrentList with initial elements
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.addAll(Arrays.asList(1, 2, 3));

        // 1) Add a non‑empty collection at a middle index
        Collection<Integer> toAdd = Arrays.asList(9, 8);
        boolean changed = list.addAll(1, toAdd);

        // Verify the method reports a change
        assertTrue("addAll should return true when elements are inserted", changed);
        // Verify size and order
        List<Integer> expected = Arrays.asList(1, 9, 8, 2, 3);
        assertEquals("List size after insertion", expected.size(), list.size());
        assertEquals("List contents after insertion", expected, list);

        // 2) Add an empty collection at the end – should not modify the list
        Collection<Integer> empty = Collections.emptyList();
        boolean unchanged = list.addAll(list.size(), empty);

        // Verify the method reports no change
        assertFalse("addAll should return false when the collection is empty", unchanged);
        // Verify list remains unchanged
        assertEquals("List should remain unchanged after adding empty collection", expected, list);
    }
}
