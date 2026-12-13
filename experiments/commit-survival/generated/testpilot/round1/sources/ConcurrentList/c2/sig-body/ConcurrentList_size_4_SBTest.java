package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentList_size_4_SBTest {

    @Test
    public void testSize() throws Exception {
        // Verify size on an empty list
        ConcurrentList<Integer> list = new ConcurrentList<>();
        assertEquals("Empty list should have size 0", 0, list.size());

        // Add a couple of elements and verify size
        list.add(1);
        list.add(2);
        assertEquals("List should have size 2 after adding two elements", 2, list.size());

        // Concurrently add many elements and verify final size
        final int threadCount = 10;
        final int perThread = 100;
        Thread[] threads = new Thread[threadCount];

        for (int i = 0; i < threadCount; i++) {
            threads[i] = new Thread(() -> {
                for (int j = 0; j < perThread; j++) {
                    list.add(j);
                }
            });
            threads[i].start();
        }

        // Wait for all threads to finish
        for (Thread t : threads) {
            t.join();
        }

        int expectedSize = 2 + threadCount * perThread;
        assertEquals("Size after concurrent adds should match expected total", expectedSize, list.size());
    }
}
