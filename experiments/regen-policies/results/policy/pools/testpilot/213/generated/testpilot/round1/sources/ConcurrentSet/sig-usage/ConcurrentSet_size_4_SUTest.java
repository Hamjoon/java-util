package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.junit.Assert.*;

public class ConcurrentSet_size_4_SUTest {

    @Test
    public void testSize() throws Exception {
        // Basic single‑threaded behavior
        ConcurrentSet<Integer> set = new ConcurrentSet<>();

        // initially empty
        assertEquals("Empty set should have size 0", 0, set.size());

        // add elements
        set.add(1);
        set.add(2);
        assertEquals("After adding two distinct elements", 2, set.size());

        // adding a duplicate must not change size
        set.add(1);
        assertEquals("Adding a duplicate element must not increase size", 2, set.size());

        // remove an element
        set.remove(1);
        assertEquals("After removing one element", 1, set.size());

        // clear the set
        set.clear();
        assertEquals("After clear the set must be empty", 0, set.size());

        // -----------------------------------------------------------------
        // Concurrency test – multiple threads add distinct values simultaneously
        // -----------------------------------------------------------------
        final int threadCount = 8;
        final int perThread = 250; // total distinct elements = threadCount * perThread
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch latch = new CountDownLatch(threadCount);

        for (int t = 0; t < threadCount; t++) {
            final int base = t * perThread;
            executor.submit(() -> {
                for (int i = 0; i < perThread; i++) {
                    set.add(base + i);
                }
                latch.countDown();
            });
        }

        // wait for all threads to finish
        latch.await();
        executor.shutdown();

        assertEquals("Concurrent adds must result in the correct total size",
                threadCount * perThread, set.size());
    }
}
