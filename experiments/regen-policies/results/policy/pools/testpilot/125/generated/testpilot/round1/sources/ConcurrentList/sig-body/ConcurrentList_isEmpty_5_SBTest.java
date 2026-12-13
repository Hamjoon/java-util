package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_isEmpty_5_SBTest {

    @Test
    public void testIsEmpty() {
        // Create an empty ConcurrentList
        ConcurrentList<String> list = new ConcurrentList<>();

        // Initially the list should be empty
        assertTrue("Newly created list must be empty", list.isEmpty());

        // Add an element and verify the list is no longer empty
        list.add("first");
        assertFalse("List should not be empty after adding an element", list.isEmpty());

        // Remove the element and verify the list becomes empty again
        list.remove(0);
        assertTrue("List should be empty after removing the only element", list.isEmpty());

        // Add multiple elements, clear the list and verify emptiness
        list.add("one");
        list.add("two");
        list.add("three");
        assertFalse("List should not be empty after adding multiple elements", list.isEmpty());

        list.clear();
        assertTrue("List should be empty after clear()", list.isEmpty());
    }
}
