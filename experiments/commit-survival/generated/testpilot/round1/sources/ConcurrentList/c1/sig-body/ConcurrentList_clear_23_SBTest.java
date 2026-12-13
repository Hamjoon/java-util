package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_clear_23_SBTest {

    @Test
    public void testClear() {
        // Create a list and populate it
        ConcurrentList<Integer> list = new ConcurrentList<>();
        assertTrue("List should start empty", list.isEmpty());

        list.add(10);
        list.add(20);
        list.add(30);
        assertEquals("List should contain three elements", 3, list.size());
        assertEquals(Integer.valueOf(10), list.get(0));
        assertEquals(Integer.valueOf(20), list.get(1));
        assertEquals(Integer.valueOf(30), list.get(2));

        // Clear the list
        list.clear();

        // Verify that the list is now empty
        assertTrue("List should be empty after clear()", list.isEmpty());
        assertEquals("Size should be zero after clear()", 0, list.size());

        // Accessing any index should now throw IndexOutOfBoundsException
        try {
            list.get(0);
            fail("Expected IndexOutOfBoundsException after clear()");
        } catch (IndexOutOfBoundsException ignored) {
            // expected
        }

        // Verify that the list can be reused after clear
        list.add(99);
        assertEquals("List should contain one element after re‑adding", 1, list.size());
        assertEquals(Integer.valueOf(99), list.get(0));
    }
}
