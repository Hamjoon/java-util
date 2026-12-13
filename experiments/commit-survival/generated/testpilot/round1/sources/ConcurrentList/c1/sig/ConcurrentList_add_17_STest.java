package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_add_17_STest {

    @Test
    public void testAdd() {
        // Create a fresh list and populate it with two elements.
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("a");
        list.add("c");

        // Insert an element in the middle and verify ordering and size.
        list.add(1, "b");
        assertEquals("Size after middle insert", 3, list.size());
        assertEquals("First element", "a", list.get(0));
        assertEquals("Inserted element", "b", list.get(1));
        assertEquals("Last element", "c", list.get(2));

        // Append an element using the size as the index.
        list.add(3, "d");
        assertEquals("Size after appending", 4, list.size());
        assertEquals("Appended element", "d", list.get(3));

        // Verify that adding at an out‑of‑range index throws the correct exception.
        try {
            list.add(5, "e");
            fail("Expected IndexOutOfBoundsException for index 5");
        } catch (IndexOutOfBoundsException ignored) {
            // Expected path.
        }

        // Insert a null element and ensure it is stored correctly.
        list.add(2, null);
        assertEquals("Size after inserting null", 5, list.size());
        assertNull("Element at index 2 should be null", list.get(2));
    }
}
