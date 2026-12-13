package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class ConcurrentList_addAll_15_SBTest {

    @Test
    public void testAddAll() {
        // Arrange: create a ConcurrentList with some initial elements
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.add(1);
        list.add(2);

        // Act 1: add a non‑empty collection
        Collection<Integer> toAdd = Arrays.asList(3, 4, 5);
        boolean changed = list.addAll(toAdd);

        // Assert 1: addAll should report a change and the list should contain all elements in order
        assertTrue("addAll should return true when elements are added", changed);
        assertEquals("List size should reflect added elements", 5, list.size());
        List<Integer> expected = Arrays.asList(1, 2, 3, 4, 5);
        assertEquals("List contents should match expected order after addAll", expected, new ArrayList<>(list));

        // Act 2: add an empty collection
        Collection<Integer> empty = Collections.emptyList();
        boolean unchanged = list.addAll(empty);

        // Assert 2: addAll should report no change and the list size must stay the same
        assertFalse("addAll should return false when adding an empty collection", unchanged);
        assertEquals("List size should remain unchanged after adding empty collection", 5, list.size());
    }
}
