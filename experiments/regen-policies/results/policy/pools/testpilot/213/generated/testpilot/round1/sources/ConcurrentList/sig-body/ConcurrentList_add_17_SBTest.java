package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_add_17_SBTest {

    @Test
    public void testAdd() {
        // Create a fresh ConcurrentList and populate it with two elements.
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("a");
        list.add("c");

        // Insert an element in the middle and verify ordering and size.
        list.add(1, "b");
        assertEquals("Size after middle insert should be 3", 3, list.size());
        assertEquals("First element should remain unchanged", "a", list.get(0));
        assertEquals("Inserted element should be at index 1", "b", list.get(1));
        assertEquals("Third element should shift to index 2", "c", list.get(2));

        // Insert at the end using the current size as the index.
        list.add(3, "d");
        assertEquals("Size after appending should be 4", 4, list.size());
        assertEquals("Appended element should be at the last index", "d", list.get(3));

        // Verify that an out‑of‑bounds index throws the expected exception.
        try {
            list.add(6, "e");
            fail("Expected IndexOutOfBoundsException for index 6");
        } catch (IndexOutOfBoundsException expected) {
            // Expected path – test passes.
        }
    }
}
