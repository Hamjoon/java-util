package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_remove_19_SUTest {

    @Test
    public void testRemove() {
        // Prepare a list with three elements
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("first");
        list.add("second");
        list.add("third");

        // Remove the element at index 1 (the middle element)
        String removed = list.remove(1);
        assertEquals("second", removed);
        assertEquals(2, list.size());
        assertEquals("first", list.get(0));
        assertEquals("third", list.get(1));

        // Remove the element now at index 0 (the first element)
        removed = list.remove(0);
        assertEquals("first", removed);
        assertEquals(1, list.size());
        assertEquals("third", list.get(0));

        // Remove the last remaining element
        removed = list.remove(0);
        assertEquals("third", removed);
        assertTrue(list.isEmpty());

        // Verify that removing from an empty list throws IndexOutOfBoundsException
        try {
            list.remove(0);
            fail("Expected IndexOutOfBoundsException when removing from an empty list");
        } catch (IndexOutOfBoundsException expected) {
            // Expected exception
        }

        // Verify that removing with a negative index throws IndexOutOfBoundsException
        list.add("only");
        try {
            list.remove(-1);
            fail("Expected IndexOutOfBoundsException for negative index");
        } catch (IndexOutOfBoundsException expected) {
            // Expected exception
        }

        // Verify that removing with an index equal to size throws IndexOutOfBoundsException
        try {
            list.remove(list.size());
            fail("Expected IndexOutOfBoundsException for index equal to size");
        } catch (IndexOutOfBoundsException expected) {
            // Expected exception
        }
    }
}
