package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

/**
 * Tests the static {@code TTLCache.shutdown()} method.
 * The test creates a cache instance (which starts the internal cleanup thread),
 * obtains the internal thread via reflection, verifies it is alive,
 * calls {@code shutdown()}, and finally checks that the thread has terminated.
 */
public class TTLCache_shutdown_16_SUTest {

    @Test
    public void testShutdown() throws Exception {
        // Create a cache instance – the constructor with a TTL (in ms) is typical.
        // The exact constructor signature may differ; adjust if necessary.
        TTLCache<String, String> cache = new TTLCache<>(500L);

        // Give the cache a moment to start its background cleanup thread.
        Thread.sleep(100);

        // Locate the *static* Thread field inside TTLCache (the cleanup thread).
        Thread cleanupThread = null;
        for (Field f : TTLCache.class.getDeclaredFields()) {
            if (Thread.class.isAssignableFrom(f.getType())
                    && Modifier.isStatic(f.getModifiers())) {
                f.setAccessible(true);
                cleanupThread = (Thread) f.get(null);
                break;
            }
        }

        // Verify that we indeed found a thread and that it is running.
        assertNotNull("TTLCache should contain a static Thread field for cleanup", cleanupThread);
        assertTrue("Cleanup thread should be alive before shutdown", cleanupThread.isAlive());

        // Invoke the static shutdown method.
        TTLCache.shutdown();

        // Wait a short time for the thread to terminate.
        cleanupThread.join(2000L);

        // After shutdown the thread must no longer be alive.
        assertFalse("Cleanup thread should be stopped after shutdown", cleanupThread.isAlive());
    }
}
