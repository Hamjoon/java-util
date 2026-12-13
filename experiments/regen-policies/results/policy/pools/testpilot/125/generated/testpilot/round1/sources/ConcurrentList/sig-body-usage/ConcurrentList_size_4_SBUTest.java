package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentList;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ConcurrentList_size_4_SBUTest {

    @Test
    public void testSize() throws Exception {
        // Create an empty ConcurrentList and verify initial size
        ConcurrentList<Integer> list = new ConcurrentList<>();
        assertEquals("Initial size should be 0", 0, list.size());
        assertTrue("List should be empty initially", list.isEmpty());

        // Add elements sequentially and verify size updates
        list.add(10);
        list.add(20);
        list.addAll(java.util.Arrays.asList(30, 40, 50));
        assertEquals("Size after adding 5 elements", 5, list.size());
        assertFalse("List should not be empty after adds", list.isEmpty());

        // Remove an element by object and verify size
        list.remove(Integer.valueOf(20));
        assertEquals("Size after removing one element by value", 4, list.size());

        // Remove an element by index and verify size
        list.remove(0);
        assertEquals("Size after removing one element by index", 3, list.size());

        // Clear the list and verify size resets to 0
        list.clear();
        assertEquals("Size after clear should be 0", 0, list.size());
        assertTrue("List should be empty after clear", list.isEmpty());

        // Concurrently add elements from multiple threads and verify final size
        java.util.concurrent.ExecutorService executor = java.util.concurrent.Executors.newFixedThreadPool(3);
        java.util.concurrent.CountDownLatch latch = new java.util.concurrent.CountDownLatch(3);

        for (int i = 0; i < 3; i++) {
            final int threadId = i;
            executor.submit(() -> {
                for (int j = 0; j < 100; j++) {
                    list.add(threadId * 100 + j);
                }
                latch.countDown();
            });
        }

        // Wait for all threads to finish
        latch.await();
        executor.shutdown();

        assertEquals("Size after concurrent adds from 3 threads (100 each)", 300, list.size());
    }
}
