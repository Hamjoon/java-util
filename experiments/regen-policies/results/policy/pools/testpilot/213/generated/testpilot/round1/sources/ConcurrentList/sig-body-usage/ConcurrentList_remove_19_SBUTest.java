package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_remove_19_SBUTest {

    @Test
    public void testRemove() {
        // Arrange: create a list with known elements
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.add(10);
        list.add(20);
        list.add(30);

        // Act: remove the element at index 1 (the value 20)
        Integer removed = list.remove(1);

        // Assert: verify the returned element and the resulting state of the list
        assertEquals(Integer.valueOf(20), removed);
        assertEquals(2, list.size());
        assertEquals(Integer.valueOf(10), list.get(0));
        assertEquals(Integer.valueOf(30), list.get(1));

        // Assert: removing with an out‑of‑range index should throw IndexOutOfBoundsException
        try {
            list.remove(5);
            fail("Expected IndexOutOfBoundsException for index 5");
        } catch (IndexOutOfBoundsException expected) {
            // expected exception
        }
    }
}
