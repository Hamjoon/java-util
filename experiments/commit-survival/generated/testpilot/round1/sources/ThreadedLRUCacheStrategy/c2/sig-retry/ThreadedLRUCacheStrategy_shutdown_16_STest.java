package com.cedarsoftware.util.cache;

import org.junit.Test;

import java.lang.reflect.Field;
import java.util.concurrent.ExecutorService;

import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_shutdown_16_STest {

    @Test
    public void testShutdown() throws Exception {
        // The strategy requires the max size and the number of background threads.
        // Use small numbers for the test – they are sufficient to start the background worker.
        @SuppressWarnings("unchecked")
        ThreadedLRUCacheStrategy cache = new ThreadedLRUCacheStrategy(10, 1);

        // Give the background thread a moment to start (if it starts lazily it will still be fine).
        Thread.sleep(50);

        // First shutdown – should stop the background processing.
        cache.shutdown();

        // Verify that the internal thread (if any) is no longer alive.
        // The implementation may keep a Thread field called "thread" or an ExecutorService called "executor".
        // Try both possibilities via reflection.
        boolean threadStopped = false;
        boolean executorShutdown = false;

        // ---- check for a Thread field named "thread" ----
        try {
            Field threadField = ThreadedLRUCacheStrategy.class.getDeclaredField("thread");
            threadField.setAccessible(true);
            Thread t = (Thread) threadField.get(cache);
            // The thread may be null if the strategy never started one; treat null as stopped.
            threadStopped = (t == null) || !t.isAlive();
        } catch (NoSuchFieldException ignored) {
            // No thread field – that's fine.
        }

        // ---- check for an ExecutorService field named "executor" ----
        try {
            Field execField = ThreadedLRUCacheStrategy.class.getDeclaredField("executor");
            execField.setAccessible(true);
            ExecutorService exec = (ExecutorService) execField.get(cache);
            // If the executor exists, it should be shut down after shutdown()
            executorShutdown = (exec == null) || exec.isShutdown();
        } catch (NoSuchFieldException ignored) {
            // No executor field – that's fine.
        }

        // At least one of the two mechanisms must indicate that background work has stopped.
        assertTrue("Background thread should be stopped or executor shut down after shutdown()",
                threadStopped || executorShutdown);

        // Calling shutdown a second time must be safe and must not throw an exception.
        cache.shutdown();

        // After shutdown, operations on the cache should not cause unexpected failures.
        // We simply verify that put/get do not throw; the exact semantics are not part of this test.
        try {
            cache.put("key", "value");
            Object v = cache.get("key");
            // The value may be null because the cache is shut down; we only care that no exception occurs.
            assertTrue(v == null || "value".equals(v));
        } catch (Exception e) {
            fail("Cache operations after shutdown should not throw, but got: " + e);
        }
    }
}
