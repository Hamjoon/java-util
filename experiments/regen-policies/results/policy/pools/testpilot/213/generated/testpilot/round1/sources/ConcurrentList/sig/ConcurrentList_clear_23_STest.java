package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Iterator;

public class ConcurrentList_clear_23_STest {

    @Test
    public void testClear() {
        // Arrange: create a list and populate it
        ConcurrentList<Integer> list = new ConcurrentList<>();
        assertTrue("List should start empty", list.isEmpty());

        list.add(1);
        list.add(2);
        list.add(3);
        assertEquals("List should contain three elements", 3, list.size());

        // Act: clear the list
        list.clear();

        // Assert: list is empty and internal state is reset
        assertEquals("After clear, size must be zero", 0, list.size());
        assertTrue("After clear, list should be empty", list.isEmpty());

        Iterator<Integer> it = list.iterator();
        assertFalse("Iterator should have no elements after clear", it.hasNext());

        // Verify that the list can be reused after clear
        list.add(4);
        assertEquals("List should contain one element after adding post‑clear", 1, list.size());
        assertEquals("The element added after clear should be retrievable", Integer.valueOf(4), list.get(0));
    }
}
