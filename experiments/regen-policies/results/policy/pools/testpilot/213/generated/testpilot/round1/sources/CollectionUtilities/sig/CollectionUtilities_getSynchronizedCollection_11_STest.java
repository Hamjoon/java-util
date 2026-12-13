package com.cedarsoftware.util;

import com.cedarsoftware.util.CollectionUtilities;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collection;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.junit.Assert.*;

public class CollectionUtilities_getSynchronizedCollection_11_STest {

    @Test
    public void testGetSynchronizedCollection() throws Exception {
        // Arrange: a non‑synchronized collection
        Collection<Integer> original = new ArrayList<>();

        // Act: obtain a synchronized wrapper
        Collection<Integer> sync = CollectionUtilities.getSynchronizedCollection(original);

        // The wrapper must be a different object (the original collection is not modified in‑place)
        assertNotSame("The synchronized collection should be a distinct wrapper", original, sync);

        // The wrapper must still reflect the original collection's contents
        original.add(1);
        assertTrue("Wrapper should see elements added to the original collection", sync.contains(1));

        // -----------------------------------------------------------------
        // Concurrency test – multiple threads add to the synchronized wrapper
        // -----------------------------------------------------------------
        final int threadCount = 8;
        final int addsPerThread = 1_000;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch startGate = new CountDownLatch(1);
        CountDownLatch doneGate = new CountDownLatch(threadCount);

        for (int t = 0; t < threadCount; t++) {
            executor.submit(() -> {
                try {
                    // Wait until all threads are ready to start together
                    startGate.await();
                    for (int i = 0; i < addsPerThread; i++) {
                        // All modifications go through the synchronized wrapper
                        sync.add(i);
                    }
                } catch (InterruptedException ignored) {
                    Thread.currentThread().interrupt();
                } finally {
                    doneGate.countDown();
                }
            });
        }

        // Release all worker threads simultaneously
        startGate.countDown();
        // Wait for all workers to finish
        doneGate.await();
        executor.shutdownNow();

        // Verify that the total number of elements added equals the expected count
        int expectedSize = threadCount * addsPerThread + 1; // +1 for the element added before the threads
        assertEquals("All concurrent adds should be accounted for", expectedSize, sync.size());
        assertEquals("Original collection must reflect the same size", expectedSize, original.size());

        // Spot‑check that the collection contains a value that each thread added
        assertTrue("The collection should contain a value added by the threads", sync.contains(0));
        assertTrue("The collection should contain a value added by the threads", sync.contains(addsPerThread - 1));
    }
}
