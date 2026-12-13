package com.cedarsoftware.util;

import com.cedarsoftware.util.ConcurrentSet;
import org.junit.Test;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.*;

public class ConcurrentSet_contains_6_SBUTest {

    @Test
    public void testContains() throws Exception {
        // Basic functionality
        ConcurrentSet<String> set = new ConcurrentSet<>();
        assertFalse("Empty set should not contain anything", set.contains("any"));
        assertFalse("Empty set should not contain null", set.contains(null));

        set.add("first");
        set.add(null);
        set.add("second");

        assertTrue("Set should contain 'first'", set.contains("first"));
        assertTrue("Set should contain null", set.contains(null));
        assertTrue("Set should contain 'second'", set.contains("second"));
        assertFalse("Set should not contain 'third'", set.contains("third"));

        // Removal should affect contains()
        set.remove("first");
        assertFalse("After removal, set should not contain 'first'", set.contains("first"));
        assertTrue("Null should still be present", set.contains(null));

        // Type safety: contains should simply return false for unrelated types
        assertFalse("Contains should return false for different type", set.contains(123));

        // Concurrency test: multiple threads add and query simultaneously
        final ConcurrentSet<Integer> intSet = new ConcurrentSet<>();
        final int threadCount = 10;
        final int perThreadAdds = 1000;
        final CountDownLatch startLatch = new CountDownLatch(1);
        final CountDownLatch doneLatch = new CountDownLatch(threadCount);
        final AtomicInteger failures = new AtomicInteger(0);

        for (int i = 0; i < threadCount; i++) {
            final int threadId = i;
            new Thread(() -> {
                try {
                    startLatch.await(); // wait for all threads to be ready
                    for (int j = 0; j < perThreadAdds; j++) {
                        int value = threadId * perThreadAdds + j;
                        intSet.add(value);
                        if (!intSet.contains(value)) {
                            failures.incrementAndGet();
                        }
                    }
                } catch (InterruptedException ignored) {
                } finally {
                    doneLatch.countDown();
                }
            }).start();
        }

        // Release all threads at once
        startLatch.countDown();
        // Wait for completion
        doneLatch.await();

        assertEquals("All added elements must be present", 0, failures.get());
        assertEquals("Set size should match total adds", threadCount * perThreadAdds, intSet.size());
    }
}
