package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_set_18_STest {

    @Test
    public void testSet() {
        // Prepare a list with known contents
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.add(1);
        list.add(2);
        list.add(3);

        // Replace the element at index 1 and verify the returned old value
        Integer oldValue = list.set(1, 20);
        assertEquals(Integer.valueOf(2), oldValue);
        // Verify that the new value is now stored at the same index
        assertEquals(Integer.valueOf(20), list.get(1));
        // The size of the list must remain unchanged after a set operation
        assertEquals(3, list.size());

        // Attempt to set an element at an index equal to the size (out of bounds)
        try {
            list.set(3, 40);
            fail("Expected IndexOutOfBoundsException for index equal to size");
        } catch (IndexOutOfBoundsException expected) {
            // expected exception
        }

        // Attempt to set an element at a negative index (out of bounds)
        try {
            list.set(-1, 5);
            fail("Expected IndexOutOfBoundsException for negative index");
        } catch (IndexOutOfBoundsException expected) {
            // expected exception
        }
    }
}
