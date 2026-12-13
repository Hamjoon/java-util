package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_isEmpty_5_SUTest {

    @Test
    public void testIsEmpty() {
        // Create a fresh ConcurrentList – it should be empty.
        ConcurrentList<Integer> list = new ConcurrentList<>();
        assertTrue("Newly created list must be empty", list.isEmpty());

        // Add a single element – the list must no longer be empty.
        list.add(42);
        assertFalse("List with one element must not be empty", list.isEmpty());

        // Remove the element using clear – the list should be empty again.
        list.clear();
        assertTrue("List after clear must be empty", list.isEmpty());

        // Add multiple elements and then remove them via removeAll – final state empty.
        list.addAll(java.util.Arrays.asList(1, 2, 3));
        assertFalse("List with multiple elements must not be empty", list.isEmpty());
        list.removeAll(java.util.Arrays.asList(1, 2, 3));
        assertTrue("List after removing all elements must be empty", list.isEmpty());
    }
}
