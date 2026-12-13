package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConcurrentList_toArray_12_SBTest {

    @Test
    public void testToArray() throws Exception {
        // Basic functionality: non‑empty list
        ConcurrentList<String> list = new ConcurrentList<>();
        list.add("alpha");
        list.add("bravo");
        list.add("charlie");

        Object[] array = list.toArray();
        assertEquals("Array length should match list size", 3, array.length);
        assertArrayEquals("Array contents should reflect list order",
                new Object[]{"alpha", "bravo", "charlie"}, array);

        // Modifying the returned array must not affect the original list
        array[0] = "delta";
        assertEquals("Original list must remain unchanged after array mutation",
                "alpha", list.get(0));

        // Empty list case
        ConcurrentList<Integer> empty = new ConcurrentList<>();
        assertArrayEquals("Empty list should produce an empty array",
                new Object[0], empty.toArray());

        // Concurrent modification scenario
        ConcurrentList<Integer> concurrent = new ConcurrentList<>();
        for (int i = 0; i < 1000; i++) {
            concurrent.add(i);
        }

        Thread adder = new Thread(() -> {
            for (int i = 1000; i < 2000; i++) {
                concurrent.add(i);
            }
        });
        adder.start();

        // Capture a snapshot while another thread may be adding elements
        Object[] snapshot = concurrent.toArray();

        // The snapshot size must be between the initial size and the final size
        assertTrue("Snapshot size should be between 1000 and 2000",
                snapshot.length >= 1000 && snapshot.length <= 2000);

        // All values in the snapshot must be within the expected range
        for (Object o : snapshot) {
            int val = (Integer) o;
            assertTrue("Snapshot element out of expected range", val >= 0 && val < 2000);
        }

        adder.join(); // ensure the background thread finishes before test ends
    }
}
