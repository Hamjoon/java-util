package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Tests for {@link UniqueIdGenerator#getUniqueId()}.
 * <p>
 * The test verifies three important contract aspects:
 * <ul>
 *   <li>Each call returns a positive value.</li>
 *   <li>Sequential calls in a single thread produce strictly increasing IDs.</li>
 *   <li>The method is safe to call from many threads concurrently – all generated IDs are unique.</li>
 * </ul>
 */
public class UniqueIdGenerator_getUniqueId_1_SUTest {

    @Test
    public void testGetUniqueId() throws Exception {
        // --------------------------------------------------------------------
        // 1. Simple sequential sanity check
        // --------------------------------------------------------------------
        final int SEQ_COUNT = 1_000;
        long previous = -1L;
        for (int i = 0; i < SEQ_COUNT; i++) {
            long id = UniqueIdGenerator.getUniqueId();
            assertTrue("ID must be positive", id > 0);
            if (previous != -1L) {
                assertTrue("IDs must be strictly increasing in a single thread", id > previous);
            }
            previous = id;
        }

        // --------------------------------------------------------------------
        // 2. Concurrency check – generate many IDs from several threads
        // --------------------------------------------------------------------
        final int THREADS = 10;
        final int IDS_PER_THREAD = 5_000;
        ExecutorService exec = Executors.newFixedThreadPool(THREADS);
        // Use a thread‑safe set to collect IDs
        Set<Long> allIds = Collections.newSetFromMap(new ConcurrentHashMap<Long, Boolean>());
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(THREADS);

        for (int t = 0; t < THREADS; t++) {
            exec.submit(() -> {
                try {
                    startLatch.await(); // make all threads start at the same moment
                    for (int i = 0; i < IDS_PER_THREAD; i++) {
                        long id = UniqueIdGenerator.getUniqueId();
                        assertTrue("Concurrent ID must be positive", id > 0);
                        // add returns false if the element was already present
                        assertTrue("Duplicate ID detected in concurrent execution", allIds.add(id));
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
        // Wait for completion (with a reasonable timeout to avoid hanging tests)
        assertTrue("Threads did not finish in time", doneLatch.await(30, TimeUnit.SECONDS));
        exec.shutdownNow();

        // Verify we received exactly the expected number of unique IDs
        int expectedTotal = THREADS * IDS_PER_THREAD;
        assertEquals("Number of unique IDs generated concurrently", expectedTotal, allIds.size());

        // --------------------------------------------------------------------
        // 3. Additional sanity: the highest ID generated should be greater
        //    than the last ID from the sequential part (monotonic across
        //    thread boundaries as well).
        // --------------------------------------------------------------------
        long maxConcurrentId = Collections.max(allIds);
        assertTrue("Maximum concurrent ID should be greater than the last sequential ID",
                maxConcurrentId > previous);
    }
}
