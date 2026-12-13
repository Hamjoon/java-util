package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Tests for {@link ConcurrentList#size()}.
 */
public class ConcurrentList_size_4_SUTest {

    @Test
    public void testSize() throws Exception {
        // 1. Empty list should report size 0
        ConcurrentList<Integer> list = new ConcurrentList<>();
        assertEquals("New list must be empty", 0, list.size());

        // 2. Adding elements updates size correctly
        list.add(10);
        list.add(20);
        list.addAll(java.util.Arrays.asList(30, 40, 50));
        assertEquals("Size after adds", 5, list.size());

        // 3. Removing elements updates size correctly
        list.remove(Integer.valueOf(20)); // remove by object
        list.remove(0);                    // remove by index (removes 10)
        assertEquals("Size after removals", 3, list.size());

        // 4. clear() resets size to 0
        list.clear();
        assertEquals("Size after clear", 0, list.size());

        // 5. Concurrent modifications – multiple threads adding elements
        final int threads = 8;
        final int perThread = 1250; // total 10,000 elements
        ExecutorService executor = Executors.newFixedThreadPool(threads);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threads);

        for (int i = 0; i < threads; i++) {
            final int threadId = i;
            executor.submit(() -> {
                try {
                    startLatch.await(); // ensure all threads start together
                    for (int j = 0; j < perThread; j++) {
                        list.add(threadId * perThread + j);
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    doneLatch.countDown();
                }
            });
        }

        // Release all worker threads
        startLatch.countDown();
        // Wait for all to finish
        doneLatch.await();
        executor.shutdownNow();

        assertEquals("Size after concurrent adds", threads * perThread, list.size());

        // Verify that all expected elements are present (order not guaranteed)
        for (int i = 0; i < threads * perThread; i++) {
            assertTrue("List should contain element " + i, list.contains(i));
        }
    }
}
