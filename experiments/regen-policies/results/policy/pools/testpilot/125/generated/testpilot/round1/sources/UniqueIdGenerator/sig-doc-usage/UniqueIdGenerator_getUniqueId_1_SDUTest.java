package com.cedarsoftware.util;

import com.cedarsoftware.util.UniqueIdGenerator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.*;
import java.util.concurrent.*;

public class UniqueIdGenerator_getUniqueId_1_SDUTest {

    @Test
    public void testGetUniqueId() throws Exception {
        // Simple sequential check – IDs must be positive and strictly increasing
        long first = UniqueIdGenerator.getUniqueId();
        assertTrue("First ID should be positive", first > 0);

        // Give the clock a chance to tick forward (2 ms is enough for most systems)
        Thread.sleep(2);

        long second = UniqueIdGenerator.getUniqueId();
        assertTrue("Second ID should be greater than the first", second > first);

        // Concurrent generation – all IDs must be unique
        final int threadCount = 20;
        final int idsPerThread = 50;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        Set<Long> generated = Collections.newSetFromMap(new ConcurrentHashMap<>());
        CountDownLatch latch = new CountDownLatch(threadCount);

        for (int i = 0; i < threadCount; i++) {
            executor.submit(() -> {
                for (int j = 0; j < idsPerThread; j++) {
                    long id = UniqueIdGenerator.getUniqueId();
                    generated.add(id);
                }
                latch.countDown();
            });
        }

        // Wait for all tasks to finish (with a reasonable timeout)
        assertTrue("All threads should finish in time", latch.await(5, TimeUnit.SECONDS));
        executor.shutdownNow();

        int expectedCount = threadCount * idsPerThread;
        assertEquals("All generated IDs should be unique", expectedCount, generated.size());

        // Verify monotonicity when IDs are ordered
        List<Long> sorted = new ArrayList<>(generated);
        Collections.sort(sorted);
        for (int i = 1; i < sorted.size(); i++) {
            assertTrue("Sorted IDs must be strictly increasing", sorted.get(i) > sorted.get(i - 1));
        }
    }
}
