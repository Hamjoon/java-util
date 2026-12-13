package com.cedarsoftware.util.cache;

import com.cedarsoftware.util.cache.ThreadedLRUCacheStrategy;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.concurrent.ExecutorService;

import static org.junit.Assert.*;

public class ThreadedLRUCacheStrategy_shutdown_16_SDTest {

    @Test
    public void testShutdown() throws Exception {
        // Locate the internal ExecutorService (the shared scheduler) via reflection.
        ExecutorService executor = null;
        for (Field f : ThreadedLRUCacheStrategy.class.getDeclaredFields()) {
            if (ExecutorService.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                executor = (ExecutorService) f.get(null);
                break;
            }
        }

        // Verify that we actually found the executor.
        assertNotNull("ThreadedLRUCacheStrategy should contain an ExecutorService field", executor);

        // The executor should be alive before shutdown.
        assertFalse("Executor should not be shut down before calling shutdown()", executor.isShutdown());

        // Call the shutdown method under test.
        ThreadedLRUCacheStrategy.shutdown();

        // After shutdown the executor must report being shut down.
        assertTrue("Executor should be shut down after calling shutdown()", executor.isShutdown());

        // Calling shutdown again must be safe and leave the executor in the same state.
        ThreadedLRUCacheStrategy.shutdown();
        assertTrue("Executor should remain shut down after a second shutdown call", executor.isShutdown());
    }
}
