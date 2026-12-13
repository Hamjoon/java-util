package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_isEmpty_5_SBTest {

    @Test
    public void testIsEmpty() {
        // Create a fresh ConcurrentList – it should be empty.
        ConcurrentList<String> list = new ConcurrentList<>();
        assertTrue("New list must be empty", list.isEmpty());

        // Add an element – the list must no longer be empty.
        list.add("first");
        assertFalse("List with one element must not be empty", list.isEmpty());

        // Remove the element – the list should be empty again.
        list.remove("first");
        assertTrue("List after removing the only element must be empty", list.isEmpty());

        // Add multiple elements and clear them using clear().
        list.add("a");
        list.add("b");
        list.add("c");
        assertFalse("List with multiple elements must not be empty", list.isEmpty());

        list.clear();
        assertTrue("List after clear() must be empty", list.isEmpty());
    }
}
