package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.*;
import java.util.*;

public class ConcurrentSet_size_4_SUTest {

    @Test
    public void testSize() throws Exception {
        // 1. Verify initial size is zero
        ConcurrentSet<Integer> set = new ConcurrentSet<>();
        assertEquals("New set should be empty", 0, set.size());

        // 2. Add elements and verify size increments correctly
        set.add(1);
        set.add(2);
        set.add(3);
        assertEquals("Size after adding three distinct elements", 3, set.size());

        // 3. Adding a duplicate must not change the size
        boolean added = set.add(2); // duplicate
        assertFalse("Adding a duplicate should return false", added);
        assertEquals("Size should remain unchanged after duplicate add", 3, set.size());

        // 4. Remove an element and verify size decrements
        boolean removed = set.remove(2);
        assertTrue("Existing element should be removed", removed);
        assertEquals("Size after removal", 2, set.size());

        // 5. Clear the set and verify size returns to zero
        set.clear();
        assertEquals("Size after clear", 0, set.size());

        // 6. Concurrency test: two threads add the same range of numbers
        final int ELEMENT_COUNT = 1000;
        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(2);

        Runnable adder = () -> {
            try {
                startLatch.await(); // wait for both threads to be ready
                for (int i = 0; i < ELEMENT_COUNT; i++) {
                    set.add(i);
                }
            } catch (InterruptedException ignored) {
            } finally {
                doneLatch.countDown();
            }
        };

        executor.submit(adder);
        executor.submit(adder);
        // Release both threads simultaneously
        startLatch.countDown();
        // Wait for both to finish
        doneLatch.await();
        executor.shutdownNow();

        // Because a set stores unique values, size must equal ELEMENT_COUNT
        assertEquals("Concurrent adds of duplicate range should result in unique element count",
                ELEMENT_COUNT, set.size());

        // Verify that all expected elements are present
        for (int i = 0; i < ELEMENT_COUNT; i++) {
            assertTrue("Set should contain element " + i, set.contains(i));
        }
    }
}
