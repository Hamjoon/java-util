package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_isEmpty_5_SBUTest {

    @Test
    public void testIsEmpty() {
        // Create a fresh ConcurrentList – it should be empty.
        ConcurrentList<Integer> list = new ConcurrentList<>();
        assertTrue("New list must be empty", list.isEmpty());

        // Add a single element – the list must no longer be empty.
        list.add(42);
        assertFalse("List with one element must not be empty", list.isEmpty());

        // Remove the element using clear – the list must be empty again.
        list.clear();
        assertTrue("List after clear must be empty", list.isEmpty());

        // Add a collection of elements – still not empty.
        list.addAll(java.util.Arrays.asList(1, 2, 3));
        assertFalse("List after bulk add must not be empty", list.isEmpty());

        // Remove all elements via removeAll – should become empty.
        list.removeAll(java.util.Arrays.asList(1, 2, 3));
        assertTrue("List after removing all elements must be empty", list.isEmpty());
    }
}
