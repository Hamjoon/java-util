package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_isEmpty_5_STest {

    @Test
    public void testIsEmpty() {
        // Create an empty ConcurrentList
        ConcurrentList<String> list = new ConcurrentList<>();

        // Initially the list should be empty
        assertTrue("Newly created list must be empty", list.isEmpty());

        // Add an element and verify the list is no longer empty
        list.add("element");
        assertFalse("List should not be empty after adding an element", list.isEmpty());

        // Remove the element and verify the list is empty again
        list.remove(0);
        assertTrue("List should be empty after removing the only element", list.isEmpty());
    }
}
