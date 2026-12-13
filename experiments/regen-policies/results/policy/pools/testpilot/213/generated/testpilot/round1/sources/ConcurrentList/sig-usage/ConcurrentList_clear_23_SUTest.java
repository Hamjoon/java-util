package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_clear_23_SUTest {

    @Test
    public void testClear() {
        // Create a fresh ConcurrentList and verify it starts empty
        ConcurrentList<Integer> list = new ConcurrentList<>();
        assertTrue("List should be empty initially", list.isEmpty());
        assertEquals("Initial size should be 0", 0, list.size());

        // Populate the list with a few elements
        list.add(10);
        list.add(20);
        list.add(30);
        assertEquals("Size after adds should be 3", 3, list.size());
        assertFalse("List should not be empty after adds", list.isEmpty());
        assertTrue("List should contain 20", list.contains(20));

        // Invoke clear and verify the list is empty again
        list.clear();
        assertTrue("List should be empty after clear", list.isEmpty());
        assertEquals("Size after clear should be 0", 0, list.size());
        assertFalse("List should not contain 10 after clear", list.contains(10));

        // Calling clear on an already empty list should have no adverse effect
        list.clear();
        assertTrue("List should remain empty after second clear", list.isEmpty());
        assertEquals("Size should still be 0 after second clear", 0, list.size());

        // After clearing, the list should still be usable
        list.add(40);
        assertEquals("Size after adding post‑clear should be 1", 1, list.size());
        assertEquals("Element at index 0 should be 40", Integer.valueOf(40), list.get(0));
    }
}
