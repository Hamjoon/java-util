package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_set_18_SBTest {

    @Test
    public void testSet() {
        // Arrange: create a list with known elements
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.add(1);
        list.add(2);
        list.add(3);

        // Act: replace the element at index 1
        Integer previous = list.set(1, 20);

        // Assert: the method returns the previous element
        assertEquals(Integer.valueOf(2), previous);
        // Assert: the list reflects the new value
        assertEquals(3, list.size());
        assertEquals(Integer.valueOf(1), list.get(0));
        assertEquals(Integer.valueOf(20), list.get(1));
        assertEquals(Integer.valueOf(3), list.get(2));

        // Assert: setting an out‑of‑bounds index throws IndexOutOfBoundsException
        try {
            list.set(5, 99);
            fail("Expected IndexOutOfBoundsException");
        } catch (IndexOutOfBoundsException expected) {
            // expected exception
        }
    }
}
