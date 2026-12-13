package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_clear_23_SBTest {

    @Test
    public void testClear() {
        // Create a ConcurrentList and populate it
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.add(10);
        list.add(20);
        list.add(30);

        // Verify the list contains the expected elements
        assertEquals("Pre‑clear size should be 3", 3, list.size());
        assertEquals(Integer.valueOf(10), list.get(0));
        assertEquals(Integer.valueOf(20), list.get(1));
        assertEquals(Integer.valueOf(30), list.get(2));

        // Clear the list
        list.clear();

        // After clear the list must be empty
        assertEquals("Post‑clear size should be 0", 0, list.size());
        assertTrue("List should report as empty after clear", list.isEmpty());

        // Adding new elements after a clear should work normally
        list.add(40);
        assertEquals("Size after adding one element should be 1", 1, list.size());
        assertEquals(Integer.valueOf(40), list.get(0));
    }
}
