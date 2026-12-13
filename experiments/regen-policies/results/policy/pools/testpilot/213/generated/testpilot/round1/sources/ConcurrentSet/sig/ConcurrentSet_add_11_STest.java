package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Tests for {@link ConcurrentSet#add(Object)}.
 */
public class ConcurrentSet_add_11_STest {

    @Test
    public void testAdd() throws Exception {
        // Simple single‑threaded semantics
        ConcurrentSet<Integer> set = new ConcurrentSet<>();
        assertTrue("First add of 1 should return true", set.add(1));
        assertFalse("Second add of the same element should return false", set.add(1));
        assertTrue("Set should contain the added element", set.contains(1));
        assertEquals("Set size should be 1", 1, set.size());

        // Multi‑threaded add of the same element – only one thread should succeed
        final int threadCount = 20;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);
        AtomicInteger successCount = new AtomicInteger(0);
        ConcurrentSet<String> concurrentSet = new ConcurrentSet<>();

        for (int i = 0; i < threadCount; i++) {
            executor.submit(() -> {
                try {
                    startLatch.await();               // wait for the go‑signal
                    if (concurrentSet.add("shared")) { // attempt to add the same value
                        successCount.incrementAndGet();
                    }
                } catch (InterruptedException ignored) {
                } finally {
                    doneLatch.countDown();
                }
            });
        }

        // Release all threads at once
        startLatch.countDown();
        // Wait for all threads to finish
        assertTrue("Threads did not finish in time", doneLatch.await(5, TimeUnit.SECONDS));
        executor.shutdownNow();

        assertEquals("Exactly one thread should have succeeded in adding the element", 1, successCount.get());
        assertTrue("Set must contain the element after concurrent adds", concurrentSet.contains("shared"));
        assertEquals("Set size must be 1 after concurrent adds", 1, concurrentSet.size());
    }
}
