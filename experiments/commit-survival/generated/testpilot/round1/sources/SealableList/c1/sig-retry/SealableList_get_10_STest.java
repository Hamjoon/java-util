package com.cedarsoftware.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class SealableList_get_10_STest {

    @Test
    public void testGet() {
        // Create a SealableList and populate it (use raw type to avoid generic inference issues)
        SealableList list = new SealableList();
        list.add(42);
        list.add(99);
        list.add(-7);

        // Verify normal get operation
        assertEquals(Integer.valueOf(42), list.get(0));
        assertEquals(Integer.valueOf(99), list.get(1));
        assertEquals(Integer.valueOf(-7), list.get(2));

        // The current SealableList implementation does not expose a public seal() method,
        // so we simply verify that read operations continue to work without sealing.
        // (If a seal method becomes available in the future, this test can be extended.)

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
