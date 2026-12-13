package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_set_18_STest {

    @Test
    public void testSet() {
        // Create a list with initial elements
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.add(1);
        list.add(2);
        list.add(3);

        // Replace element at index 1 and verify the returned old value
        Integer oldValue = list.set(1, 20);
        assertEquals(Integer.valueOf(2), oldValue);
        // Verify the new value is stored and size is unchanged
        assertEquals(Integer.valueOf(20), list.get(1));
        assertEquals(3, list.size());

        // Replace element at index 0 with null and verify behavior
        Integer oldNull = list.set(0, null);
        assertEquals(Integer.valueOf(1), oldNull);
        assertNull(list.get(0));
        assertEquals(3, list.size());

        // Attempt to set an element at an out‑of‑bounds index and expect an exception
        try {
            list.set(5, 100);
            fail("Expected IndexOutOfBoundsException for index 5");
        } catch (IndexOutOfBoundsException expected) {
            // Expected exception – test passes
        }
    }
}
