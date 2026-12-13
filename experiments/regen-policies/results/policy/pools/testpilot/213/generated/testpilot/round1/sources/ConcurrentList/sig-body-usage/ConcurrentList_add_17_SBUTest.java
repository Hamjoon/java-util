package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_add_17_SBUTest {

    @Test
    public void testAdd() {
        // Create a list with two elements
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("a");
        list.add("c");

        // Insert an element in the middle
        list.add(1, "b");
        assertEquals("List size should be 3 after insertion", 3, list.size());
        assertEquals("First element should remain unchanged", "a", list.get(0));
        assertEquals("Inserted element should be at index 1", "b", list.get(1));
        assertEquals("Third element should shift to index 2", "c", list.get(2));

        // Insert a null element at the beginning
        list.add(0, null);
        assertEquals("List size should be 4 after inserting null", 4, list.size());
        assertNull("Element at index 0 should be null", list.get(0));
        assertEquals("Previous first element should shift to index 1", "a", list.get(1));

        // Verify that adding at an out‑of‑range index throws the correct exception
        try {
            list.add(10, "x");
            fail("Expected IndexOutOfBoundsException when adding at index 10");
        } catch (IndexOutOfBoundsException expected) {
            // Expected exception – test passes
        }
    }
}
