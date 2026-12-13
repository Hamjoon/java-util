package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Tests for {@link ConcurrentList#add(Object)}.
 */
public class ConcurrentList_add_14_SUTest {

    @Test
    public void testAdd() throws Exception {
        // Basic sequential adds
        ConcurrentList<String> list = new ConcurrentList<>();
        assertTrue("First add should return true", list.add("first"));
        assertTrue("Adding null should return true", list.add(null));
        assertTrue("Second add should return true", list.add("second"));

        assertEquals("List size after three adds", 3, list.size());
        assertEquals("Element at index 0", "first", list.get(0));
        assertNull("Element at index 1 should be null", list.get(1));
        assertEquals("Element at index 2", "second", list.get(2));

        // Verify that duplicates are allowed (list semantics)
        assertTrue("Adding duplicate should return true", list.add("first"));
        assertEquals("Size after duplicate add", 4, list.size());
        assertEquals("Duplicate element should be at index 3", "first", list.get(3));

        // Concurrent adds
        final int threadCount = 10;
        final int addsPerThread = 100;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);

        for (int i = 0; i < threadCount; i++) {
            final int threadId = i;
            executor.submit(() -> {
                try {
                    startLatch.await(); // ensure all threads start together
                    for (int j = 0; j < addsPerThread; j++) {
                        list.add("t" + threadId + "-v" + j);
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    doneLatch.countDown();
                }
            });
        }

        // Release all threads
        startLatch.countDown();
        // Wait for completion
        assertTrue("All threads should finish within timeout",
                doneLatch.await(5, TimeUnit.SECONDS));

        // Shutdown executor
        executor.shutdownNow();

        // Expected size: previous 4 + (threadCount * addsPerThread)
        int expectedSize = 4 + (threadCount * addsPerThread);
        assertEquals("List size after concurrent adds", expectedSize, list.size());

        // Spot‑check a few expected values to ensure they were added
        assertTrue("List should contain a value from thread 0",
                list.contains("t0-v0"));
        assertTrue("List should contain a value from thread 9",
                list.contains("t9-v99"));
    }
}
