package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Tests for {@link UniqueIdGenerator#getUniqueId()}.
 * <p>
 * The test verifies two things:
 * <ul>
 *   <li>Sequential calls produce distinct values.</li>
 *   <li>Concurrent calls from many threads also produce distinct values, proving the internal lock works.</li>
 * </ul>
 */
public class UniqueIdGenerator_getUniqueId_1_SBTest {

    @Test
    public void testGetUniqueId() throws Exception {
        // -----------------------------------------------------------------
        // 1. Simple sequential uniqueness check
        // -----------------------------------------------------------------
        long first = UniqueIdGenerator.getUniqueId();
        long second = UniqueIdGenerator.getUniqueId();
        assertNotEquals("Two sequential IDs must differ", first, second);
        assertTrue("ID should be non‑negative", first >= 0);
        assertTrue("ID should be non‑negative", second >= 0);

        // -----------------------------------------------------------------
        // 2. Concurrent uniqueness check
        // -----------------------------------------------------------------
        final int THREAD_COUNT = 10;
        final int IDS_PER_THREAD = 200;
        final int TOTAL_IDS = THREAD_COUNT * IDS_PER_THREAD;

        ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT);
        Set<Long> allIds = Collections.synchronizedSet(new HashSet<Long>(TOTAL_IDS));
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(THREAD_COUNT);

        for (int i = 0; i < THREAD_COUNT; i++) {
            executor.submit(() -> {
                try {
                    // Wait until all threads are ready to start together
                    startLatch.await();
                    for (int j = 0; j < IDS_PER_THREAD; j++) {
                        long id = UniqueIdGenerator.getUniqueId();
                        // Add to the shared set; if a duplicate appears, the set size will be smaller later
                        allIds.add(id);
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    doneLatch.countDown();
                }
            });
        }

        // Release all worker threads simultaneously
        startLatch.countDown();

        // Wait for all workers to finish (with a reasonable timeout)
        assertTrue("Threads did not finish in time", doneLatch.await(10, TimeUnit.SECONDS));

        // Shut down the executor
        executor.shutdownNow();

        // Verify we collected exactly the expected number of unique IDs
        assertEquals("All generated IDs must be unique", TOTAL_IDS, allIds.size());

        // Additional sanity check: none of the IDs should be negative
        for (Long id : allIds) {
            assertTrue("Generated ID should be non‑negative", id >= 0);
        }
    }
}
