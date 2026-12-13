package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_remove_19_SBTest {

    @Test
    public void testRemove() {
        // Arrange: create a list with three elements
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("a");
        list.add("b");
        list.add("c");

        // Act & Assert: remove the element at index 1 (the middle element)
        String removed = list.remove(1);
        assertEquals("b", removed);
        assertEquals(2, list.size());
        assertEquals("a", list.get(0));
        assertEquals("c", list.get(1));

        // Act & Assert: remove the first element
        removed = list.remove(0);
        assertEquals("a", removed);
        assertEquals(1, list.size());
        assertEquals("c", list.get(0));

        // Act & Assert: remove the last remaining element
        removed = list.remove(0);
        assertEquals("c", removed);
        assertEquals(0, list.size());

        // Act & Assert: removing from an empty list should throw IndexOutOfBoundsException
        try {
            list.remove(0);
            fail("Expected IndexOutOfBoundsException when removing from an empty list");
        } catch (IndexOutOfBoundsException expected) {
            // expected exception
        }
    }
}
