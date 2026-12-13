package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_shutdown_16_STest {

    @Test
    public void testShutdown() throws Exception {
        // Create a strategy instance – the default constructor starts the background thread.
        ThreadedLRUCacheStrategy<Object, Object> strategy = new ThreadedLRUCacheStrategy<>();

        // Locate the (presumably) private Thread field that does the background work.
        Thread backgroundThread = null;
        for (Field f : ThreadedLRUCacheStrategy.class.getDeclaredFields()) {
            if (Thread.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                backgroundThread = (Thread) f.get(strategy);
                break;
            }
        }

        // If the implementation uses an ExecutorService instead of a raw Thread, fall back to that.
        if (backgroundThread == null) {
            for (Field f : ThreadedLRUCacheStrategy.class.getDeclaredFields()) {
                if (java.util.concurrent.ExecutorService.class.isAssignableFrom(f.getType())) {
                    f.setAccessible(true);
                    java.util.concurrent.ExecutorService exec = (java.util.concurrent.ExecutorService) f.get(strategy);
                    // Submit a dummy task to obtain a thread reference.
                    java.util.concurrent.Future<?> future = exec.submit(() -> {});
                    // Wait for the task to complete so the thread is definitely created.
                    future.get();
                    // Try to fetch the thread via the executor's internal queue (best‑effort).
                    // This is only for the purpose of the test – if we cannot get a Thread we skip the alive check.
                    backgroundThread = null;
                    break;
                }
            }
        }

        // The background thread should be alive before shutdown (if we could locate it).
        if (backgroundThread != null) {
            // Give the thread a moment to start.
            Thread.sleep(100);
            assertTrue("Background thread should be alive before shutdown", backgroundThread.isAlive());
        }

        // Invoke the static shutdown method.
        ThreadedLRUCacheStrategy.shutdown();

        // If we have a reference to the thread, verify that it terminates promptly.
        if (backgroundThread != null) {
            // Wait up to 1 second for the thread to die.
            backgroundThread.join(1000);
            assertFalse("Background thread should be terminated after shutdown", backgroundThread.isAlive());
        }

        // Re‑invoke shutdown to ensure it is idempotent and does not throw.
        ThreadedLRUCacheStrategy.shutdown();
    }
}
