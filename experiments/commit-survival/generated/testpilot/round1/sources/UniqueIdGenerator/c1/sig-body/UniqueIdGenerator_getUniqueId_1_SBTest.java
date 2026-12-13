package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.HashSet;
import java.util.Set;
import java.util.List;
import java.util.ArrayList;
import java.util.Collections;
import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * Tests for {@link UniqueIdGenerator#getUniqueId()}.
 */
public class UniqueIdGenerator_getUniqueId_1_SBTest {

    @Test
    public void testGetUniqueId() throws InterruptedException, ExecutionException {
        // ---- Single‑threaded uniqueness check ----
        int singleThreadCalls = 500;
        Set<Long> singleThreadIds = new HashSet<>(singleThreadCalls);
        for (int i = 0; i < singleThreadCalls; i++) {
            long id = UniqueIdGenerator.getUniqueId();
            // IDs should be positive (the generator never returns negative values)
            assertTrue("Generated id should be non‑negative", id >= 0);
            // No duplicate in the same thread
            assertTrue("Duplicate id detected in single‑threaded loop", singleThreadIds.add(id));
        }
        assertEquals("All generated ids should be unique in single‑threaded test",
                singleThreadCalls, singleThreadIds.size());

        // ---- Multi‑threaded uniqueness check ----
        int threadCount = 8;
        int idsPerThread = 250;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        ConcurrentLinkedQueue<Long> concurrentIds = new ConcurrentLinkedQueue<>();

        List<Callable<Void>> tasks = new ArrayList<>();
        for (int t = 0; t < threadCount; t++) {
            tasks.add(() -> {
                for (int i = 0; i < idsPerThread; i++) {
                    concurrentIds.add(UniqueIdGenerator.getUniqueId());
                }
                return null;
            });
        }

        // Submit all tasks and wait for completion
        List<Future<Void>> futures = executor.invokeAll(tasks);
        for (Future<Void> f : futures) {
            f.get(); // propagate any exception
        }
        executor.shutdownNow();

        // Verify total count and uniqueness across threads
        int totalIds = threadCount * idsPerThread;
        assertEquals("Unexpected number of ids generated in multi‑threaded test",
                totalIds, concurrentIds.size());

        Set<Long> multiThreadIdSet = new HashSet<>(concurrentIds);
        assertEquals("All generated ids should be unique across threads",
                totalIds, multiThreadIdSet.size());

        // Ensure no overlap between single‑threaded and multi‑threaded results
        Set<Long> overlapCheck = new HashSet<>(singleThreadIds);
        overlapCheck.retainAll(multiThreadIdSet);
        assertTrue("There should be no overlapping ids between single‑ and multi‑threaded runs",
                overlapCheck.isEmpty());
    }
}
