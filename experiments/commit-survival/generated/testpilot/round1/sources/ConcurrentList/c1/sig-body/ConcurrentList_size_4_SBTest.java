package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicInteger;

public class ConcurrentList_size_4_SBTest {

    @Test
    public void testSize() throws Exception {
        // Verify size on a newly created list
        ConcurrentList<Integer> list = new ConcurrentList<>();
        assertEquals("Empty list should have size 0", 0, list.size());

        // Add a few elements and verify size updates correctly
        list.add(10);
        list.add(20);
        assertEquals("List should have size 2 after two adds", 2, list.size());

        // Stress test: add elements concurrently from multiple threads
        final int threadCount = 10;
        final int addsPerThread = 100;
        Thread[] workers = new Thread[threadCount];
        for (int i = 0; i < threadCount; i++) {
            workers[i] = new Thread(() -> {
                for (int j = 0; j < addsPerThread; j++) {
                    list.add(j);
                }
            });
            workers[i].start();
        }

        // Wait for all threads to finish
        for (Thread t : workers) {
            t.join();
        }

        int expectedSize = 2 + (threadCount * addsPerThread);
        assertEquals("Size after concurrent adds should match expected total", expectedSize, list.size());
    }
}
