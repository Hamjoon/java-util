package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

public class TTLCache_shutdown_16_SUTest {

    /**
     * Verifies that {@link TTLCache#shutdown()} stops the internal cleanup thread.
     * The test creates a cache instance (which starts the background thread), asserts that the thread
     * is alive, invokes {@code shutdown()}, waits briefly, and then checks that the thread is no longer
     * alive (or has been removed from the JVM thread list).
     */
    @Test
    public void testShutdown() {
        // Create a cache instance – the default constructor starts the background cleanup thread.
        TTLCache<String, String> cache = new TTLCache<String, String>();

        // Locate the background thread that TTLCache creates.  The thread name typically contains
        // "TTLCache" (this is true for the current implementation of the library).
        Thread beforeShutdown = findTTLCacheThread();
        assertNotNull("TTLCache background thread should be started", beforeShutdown);
        assertTrue("TTLCache background thread should be alive before shutdown", beforeShutdown.isAlive());

        // Perform shutdown – this should stop the background thread.
        cache.shutdown();

        // Give the JVM a short moment to let the thread terminate.
        try {
            Thread.sleep(200);
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
        }

        // After shutdown the thread should either be gone or not alive.
        Thread afterShutdown = findTTLCacheThread();
        assertTrue("TTLCache background thread should be stopped after shutdown",
                afterShutdown == null || !afterShutdown.isAlive());
    }

    /**
     * Scans all live threads in the JVM and returns the first thread whose name contains
     * "TTLCache".  Returns {@code null} if no such thread is found.
     */
    private Thread findTTLCacheThread() {
        for (Thread t : Thread.getAllStackTraces().keySet()) {
            if (t.getName().contains("TTLCache")) {
                return t;
            }
        }
        return null;
    }
}
