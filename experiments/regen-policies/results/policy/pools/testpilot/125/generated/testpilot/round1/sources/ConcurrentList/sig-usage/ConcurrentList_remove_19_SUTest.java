package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;

public class ConcurrentList_remove_19_SUTest {

    @Test
    public void testRemove() {
        // Prepare a list with known elements
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.addAll(Arrays.asList(10, 20, 30, 40));

        // Remove element at index 1 (value 20)
        Integer removed = list.remove(1);
        assertEquals(Integer.valueOf(20), removed);
        // Verify size and order after removal
        assertEquals(3, list.size());
        assertEquals(Integer.valueOf(10), list.get(0));
        assertEquals(Integer.valueOf(30), list.get(1));
        assertEquals(Integer.valueOf(40), list.get(2));

        // Remove the last element (value 40)
        Integer removedLast = list.remove(list.size() - 1);
        assertEquals(Integer.valueOf(40), removedLast);
        assertEquals(2, list.size());
        assertEquals(Integer.valueOf(10), list.get(0));
        assertEquals(Integer.valueOf(30), list.get(1));

        // Attempt to remove with an out‑of‑bounds index (positive)
        try {
            list.remove(5);
            fail("Expected IndexOutOfBoundsException for index 5");
        } catch (IndexOutOfBoundsException expected) {
            // expected exception
        }

        // Attempt to remove with a negative index
        try {
            list.remove(-1);
            fail("Expected IndexOutOfBoundsException for negative index");
        } catch (IndexOutOfBoundsException expected) {
            // expected exception
        }
    }
}
