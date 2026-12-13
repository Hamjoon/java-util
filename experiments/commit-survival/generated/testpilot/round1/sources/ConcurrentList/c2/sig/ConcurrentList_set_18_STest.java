package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_set_18_STest {

    @Test
    public void testSet() {
        // Arrange: create a list with known elements
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.add(10);
        list.add(20);
        list.add(30);

        // Act: replace the element at index 1
        Integer previous = list.set(1, 99);

        // Assert: the returned value is the old element
        assertEquals(Integer.valueOf(20), previous);
        // The element at index 1 is now the new value
        assertEquals(Integer.valueOf(99), list.get(1));
        // The size of the list is unchanged
        assertEquals(3, list.size());

        // Verify that an out‑of‑bounds index throws the correct exception
        try {
            list.set(5, 100);
            fail("Expected IndexOutOfBoundsException for index 5");
        } catch (IndexOutOfBoundsException expected) {
            // expected
        }

        // Verify that a negative index also throws the correct exception
        try {
            list.set(-1, 0);
            fail("Expected IndexOutOfBoundsException for index -1");
        } catch (IndexOutOfBoundsException expected) {
            // expected
        }
    }
}
