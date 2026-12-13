package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_add_17_SBUTest {

    @Test
    public void testAdd() {
        // Basic insertion at a middle index
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("a");
        list.add("b");
        list.add(1, "mid");               // insert at index 1
        assertEquals(3, list.size());
        assertEquals("a",   list.get(0));
        assertEquals("mid", list.get(1));
        assertEquals("b",   list.get(2));

        // Insert at the beginning of an empty list
        ConcurrentList<Integer> empty = new ConcurrentList<>();
        empty.add(0, 10);
        assertEquals(1, empty.size());
        assertEquals(Integer.valueOf(10), empty.get(0));

        // Insert a null element
        empty.add(1, null);
        assertEquals(2, empty.size());
        assertNull(empty.get(1));

        // Verify that an out‑of‑bounds index throws the correct exception
        try {
            empty.add(5, 99);
            fail("Expected IndexOutOfBoundsException for index 5");
        } catch (IndexOutOfBoundsException expected) {
            // expected exception
        }
    }
}
