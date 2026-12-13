package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Tests for {@link ConcurrentList#size()}.
 */
public class ConcurrentList_size_4_SUTest {

    @Test
    public void testSize() throws Exception {
        // 1. Verify initial size is zero
        ConcurrentList<Integer> list = new ConcurrentList<>();
        assertEquals("New list should be empty", 0, list.size());

        // 2. Add elements and verify size increments correctly
        list.add(10);
        list.add(20);
        list.addAll(java.util.Arrays.asList(30, 40, 50));
        assertEquals("Size after adds", 5, list.size());

        // 3. Remove elements and verify size decrements
        list.remove(Integer.valueOf(20)); // remove by object
        list.remove(0);                    // remove by index (removes 10)
        assertEquals("Size after removals", 3, list.size());

        // 4. Clear the list and verify size returns to zero
        list.clear();
        assertEquals("Size after clear", 0, list.size());

        // 5. Concurrency test: multiple threads add elements concurrently
        final int threadCount = 10;
        final int addsPerThread = 100;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);

        for (int i = 0; i < threadCount; i++) {
            final int threadId = i;
            executor.submit(() -> {
                try {
                    startLatch.await(); // wait for the go‑signal
                    for (int j = 0; j < addsPerThread; j++) {
                        list.add(threadId * addsPerThread + j);
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    doneLatch.countDown();
                }
            });
        }

        // Release all threads simultaneously
        startLatch.countDown();
        // Wait for all threads to finish (with a timeout to avoid hanging tests)
        assertTrue("All threads should finish", doneLatch.await(5, TimeUnit.SECONDS));

        // Shut down executor
        executor.shutdownNow();

        // Expected total elements = threadCount * addsPerThread
        int expectedSize = threadCount * addsPerThread;
        assertEquals("Size after concurrent adds", expectedSize, list.size());
    }
}
