package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_get_8_STest {

    @Test
    public void testGet() {
        // Prepare a ConcurrentList with known elements
        ConcurrentList<Integer> list = new ConcurrentList<>();
        list.add(10);
        list.add(20);
        list.add(30);

        // Verify that get returns the correct element for each valid index
        assertEquals(Integer.valueOf(10), list.get(0));
        assertEquals(Integer.valueOf(20), list.get(1));
        assertEquals(Integer.valueOf(30), list.get(2));

        // Verify that requesting an index equal to size throws IndexOutOfBoundsException
        try {
            list.get(3);
            fail("Expected IndexOutOfBoundsException for index equal to size");
        } catch (IndexOutOfBoundsException expected) {
            // expected exception
        }

        // Verify that requesting a negative index throws IndexOutOfBoundsException
        try {
            list.get(-1);
            fail("Expected IndexOutOfBoundsException for negative index");
        } catch (IndexOutOfBoundsException expected) {
            // expected exception
        }
    }
}
