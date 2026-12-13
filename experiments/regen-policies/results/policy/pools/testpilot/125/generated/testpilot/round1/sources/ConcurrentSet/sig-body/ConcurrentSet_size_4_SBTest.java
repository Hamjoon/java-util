package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.*;

public class ConcurrentSet_size_4_SBTest {

    @Test
    public void testSize() {
        // Create an empty ConcurrentSet and verify initial size
        ConcurrentSet<Integer> set = new ConcurrentSet<>();
        assertEquals("Initial size should be 0", 0, set.size());

        // Add distinct elements and verify size increments correctly
        assertTrue(set.add(1));
        assertEquals(1, set.size());

        assertTrue(set.add(2));
        assertEquals(2, set.size());

        assertTrue(set.add(3));
        assertEquals(3, set.size());

        // Adding a duplicate element must not change the size
        assertFalse(set.add(2));
        assertEquals("Size should remain unchanged after adding duplicate", 3, set.size());

        // Remove an element and verify size decrements
        assertTrue(set.remove(2));
        assertEquals(2, set.size());

        // Removing a non‑existent element must not affect size
        assertFalse(set.remove(99));
        assertEquals("Size should stay the same when removing absent element", 2, set.size());

        // Clear the set and verify size returns to zero
        set.clear();
        assertEquals("Size after clear should be 0", 0, set.size());

        // Verify that size works correctly under concurrent modifications
        ConcurrentSet<Integer> concurrentSet = new ConcurrentSet<>();
        int threadCount = 10;
        int perThreadAdds = 1000;
        ExecutorService exec = Executors.newFixedThreadPool(threadCount);
        CountDownLatch latch = new CountDownLatch(threadCount);
        for (int i = 0; i < threadCount; i++) {
            final int base = i * perThreadAdds;
            exec.submit(() -> {
                for (int j = 0; j < perThreadAdds; j++) {
                    concurrentSet.add(base + j);
                }
                latch.countDown();
            });
        }
        try {
            latch.await(); // wait for all threads to finish
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            fail("Test interrupted");
        }
        exec.shutdownNow();

        // All added elements are unique, so size should equal total adds
        assertEquals("Size after concurrent adds", threadCount * perThreadAdds, concurrentSet.size());
    }
}
