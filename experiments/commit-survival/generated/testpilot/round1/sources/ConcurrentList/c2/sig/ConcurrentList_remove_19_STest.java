package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_remove_19_STest {

    @Test
    public void testRemove() {
        // Create and populate the list
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("a");
        list.add("b");
        list.add("c");

        // Remove the element in the middle
        String removed = list.remove(1);
        assertEquals("b", removed);
        assertEquals(2, list.size());
        assertEquals("a", list.get(0));
        assertEquals("c", list.get(1));

        // Remove the first element
        removed = list.remove(0);
        assertEquals("a", removed);
        assertEquals(1, list.size());
        assertEquals("c", list.get(0));

        // Remove the last remaining element
        removed = list.remove(0);
        assertEquals("c", removed);
        assertEquals(0, list.size());

        // Verify that removing from an empty list throws IndexOutOfBoundsException
        try {
            list.remove(0);
            fail("Expected IndexOutOfBoundsException when removing from an empty list");
        } catch (IndexOutOfBoundsException e) {
            // Expected exception
        }
    }
}
