package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_get_8_SUTest {

    @Test
    public void testGet() throws Exception {
        // Create a list and populate it
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("alpha");
        list.add("beta");
        list.add("gamma");

        // Verify normal indexed access
        assertEquals("alpha", list.get(0));
        assertEquals("beta",  list.get(1));
        assertEquals("gamma", list.get(2));

        // Verify that out‑of‑bounds indexes throw the correct exception
        try {
            list.get(3);
            fail("Expected IndexOutOfBoundsException for index 3");
        } catch (IndexOutOfBoundsException ignored) { }

        try {
            list.get(-1);
            fail("Expected IndexOutOfBoundsException for negative index");
        } catch (IndexOutOfBoundsException ignored) { }

        // Remove an element and ensure the list shifts correctly
        list.remove(1);               // removes "beta"
        assertEquals("gamma", list.get(1));

        // Add many elements concurrently to ensure get works after concurrent modifications
        Thread writer = new Thread(() -> {
            for (int i = 0; i < 1000; i++) {
                list.add("item-" + i);
            }
        });
        writer.start();
        writer.join();                // wait for the writer to finish

        // After the writer finishes, the size should reflect the added elements
        assertEquals(1002, list.size()); // 2 remaining + 1000 added

        // Spot‑check a few of the newly added elements
        assertEquals("item-0", list.get(2));
        assertEquals("item-999", list.get(1001));
    }
}
