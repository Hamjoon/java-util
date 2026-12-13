package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConcurrentSet_add_11_SUTest {

    @Test
    public void testAdd() throws Exception {
        // Create a fresh set
        ConcurrentSet<String> set = new ConcurrentSet<>();

        // 1. Adding a new non‑null element should return true and be present
        assertTrue("First add should succeed", set.add("first"));
        assertTrue("Set should contain the added element", set.contains("first"));
        assertEquals("Size should be 1 after first add", 1, set.size());

        // 2. Adding the same element again should return false and not change size
        assertFalse("Duplicate add should return false", set.add("first"));
        assertEquals("Size should remain 1 after duplicate add", 1, set.size());

        // 3. Adding null should be allowed and return true the first time
        assertTrue("Adding null the first time should succeed", set.add(null));
        assertTrue("Set should contain null", set.contains(null));
        assertEquals("Size should be 2 after adding null", 2, set.size());

        // 4. Adding null again should return false (null is treated like any other element)
        assertFalse("Adding null a second time should return false", set.add(null));
        assertEquals("Size should remain 2 after duplicate null add", 2, set.size());

        // 5. Adding a different element should succeed
        assertTrue("Adding a second distinct element should succeed", set.add("second"));
        assertTrue("Set should contain the second element", set.contains("second"));
        assertEquals("Size should be 3 after adding second element", 3, set.size());

        // 6. Concurrency sanity check: multiple threads trying to add the same element
        //    Only one thread should see a true result.
        final ConcurrentSet<String> concurrentSet = new ConcurrentSet<>();
        final String shared = "shared";
        final int threadCount = 10;
        final java.util.concurrent.CountDownLatch startLatch = new java.util.concurrent.CountDownLatch(1);
        final java.util.concurrent.CountDownLatch doneLatch = new java.util.concurrent.CountDownLatch(threadCount);
        final java.util.concurrent.atomic.AtomicInteger trueCount = new java.util.concurrent.atomic.AtomicInteger();

        for (int i = 0; i < threadCount; i++) {
            new Thread(() -> {
                try {
                    startLatch.await(); // ensure all threads start add at the same time
                    if (concurrentSet.add(shared)) {
                        trueCount.incrementAndGet();
                    }
                } catch (InterruptedException ignored) {
                } finally {
                    doneLatch.countDown();
                }
            }).start();
        }

        // Release all threads
        startLatch.countDown();
        // Wait for them to finish
        doneLatch.await();

        assertEquals("Exactly one thread should have added the element", 1, trueCount.get());
        assertTrue("Set must contain the shared element after concurrent adds", concurrentSet.contains(shared));
        assertEquals("Set size must be 1 after concurrent adds", 1, concurrentSet.size());
    }
}
