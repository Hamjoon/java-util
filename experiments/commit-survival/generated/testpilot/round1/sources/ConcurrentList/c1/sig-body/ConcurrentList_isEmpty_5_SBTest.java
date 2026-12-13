package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_isEmpty_5_SBTest {

    @Test
    public void testIsEmpty() {
        // Create a fresh ConcurrentList – it should be empty.
        ConcurrentList<String> list = new ConcurrentList<>();
        assertTrue("A newly created list must be empty", list.isEmpty());

        // Add an element and verify that the list is no longer empty.
        list.add("first");
        assertFalse("List should not be empty after adding an element", list.isEmpty());

        // Remove the element and verify that the list becomes empty again.
        list.remove("first");
        assertTrue("List should be empty after removing the only element", list.isEmpty());
    }
}
