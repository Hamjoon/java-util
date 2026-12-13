package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Tests for {@link CollectionUtilities#getSynchronizedCollection(Collection)}.
 */
public class CollectionUtilities_getSynchronizedCollection_11_STest {

    @Test
    public void testGetSynchronizedCollection() throws Exception {
        // 1. Normal (non‑null) collection – wrapper should be a different instance
        List<Integer> original = new ArrayList<>(Arrays.asList(1, 2, 3));
        Collection<Integer> sync = CollectionUtilities.getSynchronizedCollection(original);
        assertNotNull("Returned collection must not be null", sync);
        assertNotSame("Returned collection should be a wrapper, not the original", original, sync);
        assertEquals("Wrapper must reflect original size", original.size(), sync.size());

        // 2. Mutations through the wrapper must affect the original collection
        sync.add(4);
        assertTrue("Original collection must contain element added via wrapper", original.contains(4));
        assertEquals("Size must be updated in both collections", 4, original.size());

        // 3. Mutations directly on the original must be visible through the wrapper
        original.remove(Integer.valueOf(2));
        assertFalse("Wrapper must not contain element removed directly from original", sync.contains(2));
        assertEquals("Size must stay consistent after direct removal", 3, sync.size());

        // 4. Verify that the wrapper is actually synchronized.
        //    We'll perform concurrent modifications and ensure no ConcurrentModificationException
        //    and that the final size matches the expected count.
        final Collection<Integer> concurrentSync = CollectionUtilities.getSynchronizedCollection(new ArrayList<>());
        final int threadCount = 10;
        final int perThreadAdds = 1000;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);
        AtomicInteger failures = new AtomicInteger(0);

        for (int i = 0; i < threadCount; i++) {
            final int threadId = i;
            executor.submit(() -> {
                try {
                    startLatch.await(); // make all threads start together
                    for (int j = 0; j < perThreadAdds; j++) {
                        concurrentSync.add(threadId * perThreadAdds + j);
                    }
                } catch (Exception e) {
                    failures.incrementAndGet();
                } finally {
                    doneLatch.countDown();
                }
            });
        }

        // Release all threads
        startLatch.countDown();
        // Wait for completion
        doneLatch.await(5, TimeUnit.SECONDS);
        executor.shutdownNow();

        assertEquals("No thread should have failed", 0, failures.get());
        assertEquals("Final size must equal total adds", threadCount * perThreadAdds, concurrentSync.size());

        // 5. Null input should throw NullPointerException (defensive behavior)
        assertThrows(NullPointerException.class,
                () -> CollectionUtilities.getSynchronizedCollection(null));
    }
}
