package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_add_17_STest {

    @Test
    public void testAdd() {
        // Create a list and populate it with initial elements
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("a");
        list.add("b");
        list.add("c");

        // Insert an element in the middle of the list
        list.add(1, "x"); // Expected order: a, x, b, c

        // Verify size and order after insertion
        assertEquals("Size after middle insertion should be 4", 4, list.size());
        assertEquals("First element should be 'a'", "a", list.get(0));
        assertEquals("Second element should be the inserted 'x'", "x", list.get(1));
        assertEquals("Third element should be original 'b'", "b", list.get(2));
        assertEquals("Fourth element should be original 'c'", "c", list.get(3));

        // Insert an element at the end using index == size()
        list.add(4, "y"); // Expected order: a, x, b, c, y
        assertEquals("Size after end insertion should be 5", 5, list.size());
        assertEquals("Last element should be the newly added 'y'", "y", list.get(4));

        // Verify that adding at an index greater than size throws IndexOutOfBoundsException
        try {
            list.add(6, "z");
            fail("Adding at index 6 (greater than size) should throw IndexOutOfBoundsException");
        } catch (IndexOutOfBoundsException expected) {
            // Expected exception – test passes
        }
    }
}
