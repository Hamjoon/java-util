package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_indexOf_9_SBTest {

    @Test
    public void testIndexOf() throws Exception {
        // Empty list should return -1 for any element
        ConcurrentList<String> list = new ConcurrentList<>();
        assertEquals(-1, list.indexOf("any"));

        // Populate the list with distinct values and a null element
        list.add("alpha");
        list.add("beta");
        list.add(null);
        list.add("gamma");

        // Verify correct indices for existing elements
        assertEquals(0, list.indexOf("alpha"));
        assertEquals(1, list.indexOf("beta"));
        assertEquals(2, list.indexOf(null));
        assertEquals(3, list.indexOf("gamma"));

        // Verify -1 for a non‑present element
        assertEquals(-1, list.indexOf("delta"));

        // Add a duplicate element at the front and ensure the first occurrence is returned
        list.add(0, "alpha");
        assertEquals(0, list.indexOf("alpha"));

        // Simple concurrency test: while another thread appends many items,
        // repeatedly call indexOf for a known element and ensure it stays consistent.
        Thread writer = new Thread(() -> {
            for (int i = 0; i < 1000; i++) {
                list.add("extra-" + i);
            }
        });
        writer.start();

        // Repeatedly query indexOf while the writer thread is running
        for (int i = 0; i < 100; i++) {
            assertEquals(0, list.indexOf("alpha"));
        }

        // Ensure the writer thread finishes before the test ends
        writer.join();
    }
}
