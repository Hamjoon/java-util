package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.concurrent.ScheduledExecutorService;

/**
 * Tests the {@code TTLCache.shutdown()} method.
 */
public class TTLCache_shutdown_16_SDTest {

    @Test
    public void testShutdown() throws Exception {
        // Ensure the shared scheduler is initialized by creating a cache instance.
        TTLCache<String, String> cache = new TTLCache<>(1000L);
        cache.put("key", "value");

        // Access the private static scheduler field via reflection.
        Field schedulerField = TTLCache.class.getDeclaredField("scheduler");
        schedulerField.setAccessible(true);
        ScheduledExecutorService scheduler = (ScheduledExecutorService) schedulerField.get(null);
        assertNotNull("Scheduler should have been initialized", scheduler);
        assertFalse("Scheduler should not be shut down before calling shutdown()", scheduler.isShutdown());

        // Call the shutdown method under test.
        TTLCache.shutdown();

        // Verify that the scheduler is now shut down.
        assertTrue("Scheduler should be shut down after calling TTLCache.shutdown()", scheduler.isShutdown());

        // Additional sanity check: subsequent calls to shutdown should be safe and idempotent.
        TTLCache.shutdown(); // should not throw
        assertTrue("Scheduler should remain shut down after a second shutdown call", scheduler.isShutdown());
    }
}
