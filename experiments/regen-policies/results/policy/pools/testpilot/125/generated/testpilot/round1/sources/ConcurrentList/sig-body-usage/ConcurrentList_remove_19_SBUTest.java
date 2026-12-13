package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;

public class ConcurrentList_remove_19_SBUTest {

    @Test
    public void testRemove() {
        // Arrange: create a list with known elements
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.addAll(Arrays.asList(10, 20, 30));

        // Pre‑condition checks
        assertEquals("Initial size should be 3", 3, list.size());
        assertEquals(Integer.valueOf(10), list.get(0));
        assertEquals(Integer.valueOf(20), list.get(1));
        assertEquals(Integer.valueOf(30), list.get(2));

        // Act: remove the element at index 1
        Integer removed = list.remove(1);

        // Assert: verify the removed element and the resulting list state
        assertEquals("Removed element should be the one at index 1", Integer.valueOf(20), removed);
        assertEquals("Size should decrease by one", 2, list.size());
        assertEquals(Integer.valueOf(10), list.get(0));
        assertEquals(Integer.valueOf(30), list.get(1));

        // Act & Assert: removing with an out‑of‑bounds index should throw
        try {
            list.remove(5);
            fail("Expected IndexOutOfBoundsException for index 5");
        } catch (IndexOutOfBoundsException expected) {
            // expected exception
        }
    }
}
