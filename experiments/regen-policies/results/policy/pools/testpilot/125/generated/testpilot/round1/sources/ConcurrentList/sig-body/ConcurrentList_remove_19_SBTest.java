package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_remove_19_SBTest {

    @Test
    public void testRemove() {
        // Create a ConcurrentList and populate it
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.add(10);
        list.add(20);
        list.add(30);

        // Remove the element at index 1 (value 20)
        Integer removed = list.remove(1);
        assertEquals(Integer.valueOf(20), removed);
        assertEquals(2, list.size());
        assertEquals(Integer.valueOf(10), list.get(0));
        assertEquals(Integer.valueOf(30), list.get(1));

        // Remove the first element (value 10)
        removed = list.remove(0);
        assertEquals(Integer.valueOf(10), removed);
        assertEquals(1, list.size());
        assertEquals(Integer.valueOf(30), list.get(0));

        // Remove the last remaining element (value 30)
        removed = list.remove(0);
        assertEquals(Integer.valueOf(30), removed);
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
