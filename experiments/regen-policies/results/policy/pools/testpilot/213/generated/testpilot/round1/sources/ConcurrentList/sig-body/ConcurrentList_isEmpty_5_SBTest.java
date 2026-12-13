package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_isEmpty_5_SBTest {

    @Test
    public void testIsEmpty() {
        // Create an empty ConcurrentList
        ConcurrentList<String> list = new ConcurrentList<>();

        // The newly created list must be empty
        assertTrue("A newly created list should be empty", list.isEmpty());

        // Add an element and verify the list is no longer empty
        list.add("first");
        assertFalse("List should not be empty after adding an element", list.isEmpty());

        // Remove the element and verify the list becomes empty again
        list.remove(0);
        assertTrue("List should be empty after removing the only element", list.isEmpty());
    }
}
