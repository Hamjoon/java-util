package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_size_4_STest {

    @Test
    public void testSize() {
        // Create an empty ConcurrentList and verify its size is zero.
        ConcurrentList<String> list = new ConcurrentList<>();
        assertEquals("Empty list should have size 0", 0, list.size());

        // Add three elements and verify the size reflects the additions.
        list.add("first");
        list.add("second");
        list.add("third");
        assertEquals("List should have size 3 after three adds", 3, list.size());

        // Remove one element and verify the size decreases accordingly.
        list.remove("second");
        assertEquals("List should have size 2 after removing one element", 2, list.size());

        // Clear the list and verify the size returns to zero.
        list.clear();
        assertEquals("List should have size 0 after clear()", 0, list.size());

        // Add a null element (ConcurrentList permits nulls) and verify size is 1.
        list.add(null);
        assertEquals("List should have size 1 after adding a null element", 1, list.size());
    }
}
