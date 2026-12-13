package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_add_17_SBTest {

    @Test
    public void testAdd() {
        // Create a ConcurrentList with initial elements
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("a");
        list.add("b");
        list.add("c");

        // Insert at middle index
        list.add(1, "x"); // expected: a, x, b, c
        assertEquals("Size after middle insert", 4, list.size());
        assertEquals("Element at index 0", "a", list.get(0));
        assertEquals("Element at index 1 (inserted)", "x", list.get(1));
        assertEquals("Element at index 2", "b", list.get(2));
        assertEquals("Element at index 3", "c", list.get(3));

        // Insert at the end (append via index)
        list.add(list.size(), "y"); // expected: a, x, b, c, y
        assertEquals("Size after appending", 5, list.size());
        assertEquals("Last element after appending", "y", list.get(4));

        // Insert at the beginning
        list.add(0, "z"); // expected: z, a, x, b, c, y
        assertEquals("Size after prepending", 6, list.size());
        assertEquals("First element after prepending", "z", list.get(0));
        assertEquals("Second element after prepending", "a", list.get(1));

        // Verify the whole order
        String[] expected = {"z", "a", "x", "b", "c", "y"};
        for (int i = 0; i < expected.length; i++) {
            assertEquals("Element at index " + i, expected[i], list.get(i));
        }

        // Verify that an out‑of‑bounds index throws the correct exception
        try {
            list.add(100, "bad");
            fail("Expected IndexOutOfBoundsException for index 100");
        } catch (IndexOutOfBoundsException ignored) {
            // expected
        }

        try {
            list.add(-1, "bad");
            fail("Expected IndexOutOfBoundsException for negative index");
        } catch (IndexOutOfBoundsException ignored) {
            // expected
        }
    }
}
