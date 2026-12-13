package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_remove_19_STest {

    @Test
    public void testRemove() {
        // Arrange: create a list with three elements
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("a");
        list.add("b");
        list.add("c");

        // Act: remove the element at index 1 (the middle element)
        String removed = list.remove(1);

        // Assert: verify the removed element and the resulting list state
        assertEquals("b", removed);
        assertEquals(2, list.size());
        assertEquals("a", list.get(0));
        assertEquals("c", list.get(1));

        // Act: remove the first element
        String removedFirst = list.remove(0);

        // Assert: verify the removed element and the resulting list state
        assertEquals("a", removedFirst);
        assertEquals(1, list.size());
        assertEquals("c", list.get(0));

        // Act & Assert: removing with an out‑of‑range index should throw IndexOutOfBoundsException
        try {
            list.remove(5);
            fail("Expected IndexOutOfBoundsException for index 5");
        } catch (IndexOutOfBoundsException expected) {
            // expected exception
        }
    }
}
