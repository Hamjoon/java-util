package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_set_18_SBTest {

    @Test
    public void testSet() {
        // Create a ConcurrentList with three elements
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("a");
        list.add("b");
        list.add("c");

        // Replace element at index 1 and verify the returned old value and new state
        String old = list.set(1, "x");
        assertEquals("b", old);
        assertEquals("x", list.get(1));
        assertEquals(3, list.size());

        // Replace element at index 0
        old = list.set(0, "y");
        assertEquals("a", old);
        assertEquals("y", list.get(0));

        // Replace element at the last index
        old = list.set(2, "z");
        assertEquals("c", old);
        assertEquals("z", list.get(2));

        // Verify that an out‑of‑bounds index throws the correct exception
        try {
            list.set(3, "out");
            fail("Expected IndexOutOfBoundsException for index 3");
        } catch (IndexOutOfBoundsException e) {
            // Expected exception
        }
    }
}
