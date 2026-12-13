package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class ConcurrentList_addAll_16_STest {

    @Test
    public void testAddAll() {
        // Prepare a list with initial elements
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.add(1);
        list.add(2);
        list.add(3);

        // Add a non‑empty collection at a valid index
        List<Integer> toAdd = Arrays.asList(10, 20);
        boolean changed = list.addAll(1, toAdd);
        assertTrue("addAll should report a change when collection is non‑empty", changed);
        assertEquals("Size should reflect added elements", 5, list.size());
        assertEquals(Integer.valueOf(1), list.get(0));
        assertEquals(Integer.valueOf(10), list.get(1));
        assertEquals(Integer.valueOf(20), list.get(2));
        assertEquals(Integer.valueOf(2), list.get(3));
        assertEquals(Integer.valueOf(3), list.get(4));

        // Add an empty collection – should not modify the list and return false
        List<Integer> empty = Collections.emptyList();
        boolean unchanged = list.addAll(2, empty);
        assertFalse("addAll should return false when collection is empty", unchanged);
        assertEquals("Size must remain unchanged after adding empty collection", 5, list.size());

        // Attempt to add at an out‑of‑bounds index – should throw IndexOutOfBoundsException
        try {
            list.addAll(100, toAdd);
            fail("Expected IndexOutOfBoundsException for index out of range");
        } catch (IndexOutOfBoundsException expected) {
            // Expected exception – test passes
        }
    }
}
