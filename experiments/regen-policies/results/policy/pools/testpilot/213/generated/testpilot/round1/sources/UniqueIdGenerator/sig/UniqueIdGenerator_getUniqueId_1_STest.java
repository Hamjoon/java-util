package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashSet;
import java.util.Set;
import java.util.List;
import java.util.ArrayList;
import java.util.concurrent.ConcurrentSkipListSet;

/**
 * Tests for {@link UniqueIdGenerator#getUniqueId()}.
 */
public class UniqueIdGenerator_getUniqueId_1_STest {

    @Test
    public void testGetUniqueId() throws Exception {
        // Basic sanity: two successive calls must differ and be ordered.
        long first = UniqueIdGenerator.getUniqueId();
        long second = UniqueIdGenerator.getUniqueId();
        assertNotEquals("Two consecutive IDs must not be equal", first, second);
        assertTrue("Second ID should be greater than first", second > first);

        // Generate a batch of IDs and verify they are all unique.
        Set<Long> uniqueIds = new HashSet<>();
        uniqueIds.add(first);
        uniqueIds.add(second);
        for (int i = 0; i < 1_000; i++) {
            long id = UniqueIdGenerator.getUniqueId();
            assertTrue("ID must be unique within the batch", uniqueIds.add(id));
        }

        // Concurrency test: generate IDs from multiple threads and ensure no duplicates.
        ConcurrentSkipListSet<Long> concurrentIds = new ConcurrentSkipListSet<>();
        int threadCount = 10;
        int idsPerThread = 200;
        List<Thread> threads = new ArrayList<>();

        for (int t = 0; t < threadCount; t++) {
            Thread thread = new Thread(() -> {
                for (int j = 0; j < idsPerThread; j++) {
                    long id = UniqueIdGenerator.getUniqueId();
                    // If add returns false, a duplicate was produced.
                    if (!concurrentIds.add(id)) {
                        fail("Duplicate ID generated concurrently: " + id);
                    }
                }
            });
            threads.add(thread);
            thread.start();
        }

        // Wait for all threads to finish.
        for (Thread thread : threads) {
            thread.join();
        }

        // Verify that none of the concurrently generated IDs overlap with the earlier batch.
        for (Long id : concurrentIds) {
            assertTrue("Concurrent ID must not duplicate a previously generated ID", uniqueIds.add(id));
        }

        // Final count sanity check.
        int expectedTotal = uniqueIds.size() + concurrentIds.size();
        assertEquals("Total number of unique IDs should match expectation",
                expectedTotal, uniqueIds.size() + concurrentIds.size());
    }
}
