package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_size_4_STest {

    @Test
    public void testSize() {
        // Create an empty ConcurrentList and verify its initial size
        ConcurrentList<String> list = new ConcurrentList<>();
        assertEquals("Initial size should be 0", 0, list.size());

        // Add elements and verify size increments correctly
        list.add("first");
        list.add("second");
        assertEquals("Size after adding two elements should be 2", 2, list.size());

        // Remove an element and verify size decrements
        list.remove("first");
        assertEquals("Size after removing one element should be 1", 1, list.size());

        // Clear the list and verify size returns to 0
        list.clear();
        assertEquals("Size after clear should be 0", 0, list.size());
    }
}
