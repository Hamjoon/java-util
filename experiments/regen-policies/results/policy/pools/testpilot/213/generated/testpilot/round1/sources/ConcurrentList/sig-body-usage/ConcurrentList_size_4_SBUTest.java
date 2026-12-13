package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Tests for {@link ConcurrentList#size()}.
 */
public class ConcurrentList_size_4_SBUTest {

    @Test
    public void testSize() throws Exception {
        // Basic sequential usage
        ConcurrentList<Integer> list = new ConcurrentList<>();
        assertEquals("Initial size should be 0", 0, list.size());

        list.add(1);
        list.addAll(Arrays.asList(2, 3));
        assertEquals("Size after adding three elements", 3, list.size());

        // Remove one element by index and one by value
        list.remove(0);                     // removes the element '1'
        list.remove(Integer.valueOf(2));    // removes the element '2'
        assertEquals("Size after two removals", 1, list.size());

        // Concurrent modifications
        final int threadCount = 10;
        final int perThread = 1000;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);

        for (int i = 0; i < threadCount; i++) {
            executor.submit(() -> {
                try {
                    startLatch.await(); // ensure all threads start at the same time
                    for (int j = 0; j < perThread; j++) {
                        list.add(j);
                    }
                } catch (InterruptedException ignored) {
                } finally {
                    doneLatch.countDown();
                }
            });
        }

        // Release all worker threads
        startLatch.countDown();
        // Wait for all workers to finish
        doneLatch.await();
        executor.shutdown();
        executor.awaitTermination(5, TimeUnit.SECONDS);

        int expectedSize = 1 + threadCount * perThread; // 1 element left from earlier + all added concurrently
        assertEquals("Size after concurrent adds", expectedSize, list.size());
    }
}
