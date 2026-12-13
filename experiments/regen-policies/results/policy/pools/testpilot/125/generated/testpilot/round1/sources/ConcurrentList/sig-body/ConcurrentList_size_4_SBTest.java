package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_size_4_SBTest {

    @Test
    public void testSize() {
        // Create an empty ConcurrentList and verify its initial size is zero
        ConcurrentList<Integer> list = new ConcurrentList<>();
        assertEquals("Initial size should be 0", 0, list.size());

        // Add a few elements and verify the size updates accordingly
        list.add(10);
        list.add(20);
        list.add(30);
        assertEquals("Size after adding three elements should be 3", 3, list.size());

        // Remove one element and verify the size decreases
        list.remove(Integer.valueOf(20));
        assertEquals("Size after removing one element should be 2", 2, list.size());

        // Clear the list and verify the size returns to zero
        list.clear();
        assertEquals("Size after clearing the list should be 0", 0, list.size());
    }
}
