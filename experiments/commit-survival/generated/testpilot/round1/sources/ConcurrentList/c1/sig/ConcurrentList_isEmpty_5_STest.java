package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_isEmpty_5_STest {

    @Test
    public void testIsEmpty() {
        // Create a fresh ConcurrentList instance
        ConcurrentList<String> list = new ConcurrentList<>();

        // 1. The newly created list must be empty
        assertTrue("A newly created list should be empty", list.isEmpty());

        // 2. After adding an element, the list must report non‑empty
        list.add("first");
        assertFalse("List should not be empty after adding an element", list.isEmpty());

        // 3. Remove the element and verify the list is empty again
        list.remove(0);
        assertTrue("List should be empty after removing the only element", list.isEmpty());
    }
}
