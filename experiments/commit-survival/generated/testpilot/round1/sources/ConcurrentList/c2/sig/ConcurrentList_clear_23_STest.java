package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Iterator;

public class ConcurrentList_clear_23_STest {

    @Test
    public void testClear() {
        // Create a list and populate it
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.add(1);
        list.add(2);
        list.add(3);

        // Verify initial state
        assertEquals("List should contain 3 elements before clear", 3, list.size());
        assertFalse("List should not be empty before clear", list.isEmpty());

        // Clear the list
        list.clear();

        // Verify that the list is empty after clear
        assertEquals("List size should be 0 after clear", 0, list.size());
        assertTrue("List should be empty after clear", list.isEmpty());

        // Verify iterator has no elements
        Iterator<Integer> it = list.iterator();
        assertFalse("Iterator should have no next element after clear", it.hasNext());

        // Verify that accessing any index throws IndexOutOfBoundsException
        try {
            list.get(0);
            fail("Expected IndexOutOfBoundsException when accessing element after clear");
        } catch (IndexOutOfBoundsException expected) {
            // expected
        }

        // Verify that the list can be reused after clear
        list.add(42);
        assertEquals("List should contain 1 element after adding post‑clear", 1, list.size());
        assertEquals("The element added after clear should be retrievable", Integer.valueOf(42), list.get(0));
    }
}
