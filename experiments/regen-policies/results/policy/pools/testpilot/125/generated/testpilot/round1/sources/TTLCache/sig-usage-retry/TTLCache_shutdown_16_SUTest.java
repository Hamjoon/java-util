package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

/**
 * Tests the static {@code TTLCache.shutdown()} method.
 * The test creates a cache instance (which starts the internal cleanup thread),
 * locates the cleanup thread by scanning all live threads (the thread name contains
 * “TTLCache”), verifies it is alive, calls {@code shutdown()}, and finally checks that
 * the thread has terminated.
 */
public class TTLCache_shutdown_16_SUTest {

    /**
     * Finds the TTLCache cleanup thread among all live threads.
     *
     * @return the cleanup thread, or {@code null} if none could be found
     */
    private Thread findCleanupThread() {
        // Thread.getAllStackTraces() returns a map of all live threads to their stack traces.
        // The cleanup thread created by TTLCache is named “TTLCache‑Cleanup‑Thread”
        // (or something containing “TTLCache”).  We therefore look for that substring.
        for (Thread t : Thread.getAllStackTraces().keySet()) {
            if (t.getName().contains("TTLCache")) {
                return t;
            }
        }
        return null;
    }

    @Test
    public void testShutdown() throws Exception {
        // Create a cache instance – the constructor with a TTL (in ms) is typical.
        TTLCache<String, String> cache = new TTLCache<>(500L);

        // Give the cache a moment to start its background cleanup thread.
        Thread.sleep(100);

        // Locate the cleanup thread by scanning all live threads.
        Thread cleanupThread = findCleanupThread();

        // Verify that we indeed found a thread and that it is running.
        assertNotNull("TTLCache should have started a cleanup thread", cleanupThread);
        assertTrue("Cleanup thread should be alive before shutdown", cleanupThread.isAlive());

        // Invoke the static shutdown method.
        TTLCache.shutdown();

        // Wait a short time for the thread to terminate.
        cleanupThread.join(2000L);

        // After shutdown the thread must no longer be alive.
        assertFalse("Cleanup thread should be stopped after shutdown", cleanupThread.isAlive());
    }
}
