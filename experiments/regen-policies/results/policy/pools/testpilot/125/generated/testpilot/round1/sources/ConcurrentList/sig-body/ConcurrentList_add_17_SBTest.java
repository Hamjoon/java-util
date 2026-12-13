package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_add_17_SBTest {

    @Test
    public void testAdd() {
        // Create a ConcurrentList and populate it with initial values.
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.add(0);
        list.add(1);
        list.add(2);

        // Insert an element in the middle of the list.
        list.add(1, 99);
        assertEquals("Size should be 4 after insertion", 4, list.size());
        assertEquals(Integer.valueOf(0), list.get(0));
        assertEquals(Integer.valueOf(99), list.get(1));
        assertEquals(Integer.valueOf(1), list.get(2));
        assertEquals(Integer.valueOf(2), list.get(3));

        // Append an element using index == size().
        list.add(list.size(), 100);
        assertEquals("Size should be 5 after appending", 5, list.size());
        assertEquals(Integer.valueOf(100), list.get(4));

        // Verify that adding at a negative index throws IndexOutOfBoundsException.
        try {
            list.add(-1, 5);
            fail("Expected IndexOutOfBoundsException for negative index");
        } catch (IndexOutOfBoundsException expected) {
            // Expected exception.
        }

        // Verify that adding beyond the current size throws IndexOutOfBoundsException.
        try {
            list.add(list.size() + 1, 5);
            fail("Expected IndexOutOfBoundsException for index greater than size");
        } catch (IndexOutOfBoundsException expected) {
            // Expected exception.
        }
    }
}
