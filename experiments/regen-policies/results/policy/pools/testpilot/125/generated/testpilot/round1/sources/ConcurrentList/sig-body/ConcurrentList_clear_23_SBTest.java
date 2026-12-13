package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_clear_23_SBTest {

    @Test
    public void testClear() {
        // Create an empty ConcurrentList
        ConcurrentList<Integer> list = new ConcurrentList<>();

        // Verify it starts empty
        assertTrue(list.isEmpty());
        assertEquals(0, list.size());

        // Populate the list
        list.add(10);
        list.add(20);
        list.add(30);

        // Verify contents before clear
        assertEquals(3, list.size());
        assertTrue(list.contains(20));

        // Perform the clear operation
        list.clear();

        // Verify the list is empty after clear
        assertTrue(list.isEmpty());
        assertEquals(0, list.size());

        // Accessing any element should now throw IndexOutOfBoundsException
        try {
            list.get(0);
            fail("Expected IndexOutOfBoundsException after clear()");
        } catch (IndexOutOfBoundsException expected) {
            // expected exception
        }

        // Clearing an already‑empty list should be a no‑op and not throw
        list.clear();
        assertTrue(list.isEmpty());
    }
}
