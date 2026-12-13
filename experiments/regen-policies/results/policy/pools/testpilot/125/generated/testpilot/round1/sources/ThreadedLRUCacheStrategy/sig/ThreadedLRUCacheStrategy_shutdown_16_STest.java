package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_shutdown_16_STest {

    @Test
    public void testShutdown() throws Exception {
        // Locate the first static Thread field inside ThreadedLRUCacheStrategy
        Field threadField = null;
        for (Field f : ThreadedLRUCacheStrategy.class.getDeclaredFields()) {
            if (Thread.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                // static field -> pass null as the instance
                Thread candidate = (Thread) f.get(null);
                if (candidate != null) {
                    threadField = f;
                    break;
                }
            }
        }

        // If no live thread was found, force creation of a strategy instance
        // which should start the background thread.
        if (threadField == null) {
            // Create a dummy instance; the constructor is package‑private but we are
            // in the same package, so we can instantiate it directly.
            ThreadedLRUCacheStrategy dummy = new ThreadedLRUCacheStrategy();
            // Re‑search for the thread field now that the thread should exist.
            for (Field f : ThreadedLRUCacheStrategy.class.getDeclaredFields()) {
                if (Thread.class.isAssignableFrom(f.getType())) {
                    f.setAccessible(true);
                    Thread candidate = (Thread) f.get(null);
                    if (candidate != null) {
                        threadField = f;
                        break;
                    }
                }
            }
        }

        assertNotNull("ThreadedLRUCacheStrategy should have a static Thread field that is initialized", threadField);
        Thread backgroundThread = (Thread) threadField.get(null);
        assertNotNull("Background thread should be non‑null before shutdown", backgroundThread);
        assertTrue("Background thread should be alive before shutdown", backgroundThread.isAlive());

        // Invoke the shutdown method under test
        ThreadedLRUCacheStrategy.shutdown();

        // Give the thread a moment to terminate
        backgroundThread.join(2000L); // wait up to 2 seconds

        // After shutdown the static field may have been cleared (set to null) or the thread stopped.
        Thread afterShutdown = (Thread) threadField.get(null);
        if (afterShutdown != null) {
            assertFalse("Background thread should no longer be alive after shutdown", afterShutdown.isAlive());
        } else {
            // Field cleared – acceptable outcome.
            assertNull("Thread field should be null after shutdown", afterShutdown);
        }
    }
}
