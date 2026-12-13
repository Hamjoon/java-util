package com.cedarsoftware.util;

import com.cedarsoftware.util.SealableList;
import org.junit.Test;
import static org.junit.Assert.*;

public class SealableList_get_10_STest {

    @Test
    public void testGet() {
        // Create a SealableList and populate it
        SealableList<Integer> list = new SealableList<>();
        list.add(42);
        list.add(99);
        list.add(-7);

        // Verify normal get operation
        assertEquals(Integer.valueOf(42), list.get(0));
        assertEquals(Integer.valueOf(99), list.get(1));
        assertEquals(Integer.valueOf(-7), list.get(2));

        // Verify that get works after the list is sealed (no mutation allowed, but reads should succeed)
        list.seal(); // assuming SealableList provides a seal() method
        assertEquals(Integer.valueOf(42), list.get(0));
        assertEquals(Integer.valueOf(99), list.get(1));
        assertEquals(Integer.valueOf(-7), list.get(2));

        // Verify that an out‑of‑bounds index throws the expected exception
        try {
            list.get(3);
            fail("Expected IndexOutOfBoundsException for index 3");
        } catch (IndexOutOfBoundsException expected) {
            // expected exception
        }

        try {
            list.get(-1);
            fail("Expected IndexOutOfBoundsException for index -1");
        } catch (IndexOutOfBoundsException expected) {
            // expected exception
        }
    }
}
