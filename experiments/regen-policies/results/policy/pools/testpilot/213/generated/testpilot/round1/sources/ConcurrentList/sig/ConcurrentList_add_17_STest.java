package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_add_17_STest {

    @Test
    public void testAdd() {
        // Create an empty ConcurrentList
        ConcurrentList<String> list = new ConcurrentList<>();

        // Add at the beginning of an empty list
        list.add(0, "a");
        assertEquals("Size should be 1 after first add", 1, list.size());
        assertEquals("Element at index 0 should be 'a'", "a", list.get(0));

        // Add at the end (index == size)
        list.add(1, "c");
        assertEquals("Size should be 2 after adding at the end", 2, list.size());
        assertEquals("Element at index 1 should be 'c'", "c", list.get(1));

        // Add in the middle (index 1)
        list.add(1, "b");
        assertEquals("Size should be 3 after inserting in the middle", 3, list.size());
        assertEquals("Element at index 0 should still be 'a'", "a", list.get(0));
        assertEquals("Element at index 1 should now be 'b'", "b", list.get(1));
        assertEquals("Element at index 2 should be 'c'", "c", list.get(2));

        // Add a null element at the end
        list.add(3, null);
        assertEquals("Size should be 4 after adding null", 4, list.size());
        assertNull("Element at index 3 should be null", list.get(3));

        // Verify that adding beyond the current size throws IndexOutOfBoundsException
        try {
            list.add(5, "x");
            fail("Adding at index > size should throw IndexOutOfBoundsException");
        } catch (IndexOutOfBoundsException ignored) {
            // expected
        }

        // Verify that adding at a negative index throws IndexOutOfBoundsException
        try {
            list.add(-1, "y");
            fail("Adding at a negative index should throw IndexOutOfBoundsException");
        } catch (IndexOutOfBoundsException ignored) {
            // expected
        }
    }
}
