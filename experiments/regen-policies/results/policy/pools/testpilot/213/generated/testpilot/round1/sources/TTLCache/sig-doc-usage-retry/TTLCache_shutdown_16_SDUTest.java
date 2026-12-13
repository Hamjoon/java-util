package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.concurrent.ScheduledExecutorService;

/**
 * Tests the static {@code TTLCache.shutdown()} method.
 * The test verifies that the internal scheduler is present before shutdown,
 * that {@code shutdown()} does not throw, and that the scheduler is
 * marked as shut down after the call.
 */
public class TTLCache_shutdown_16_SDUTest {

    @Test
    public void testShutdown() throws Exception {
        // Force the TTLCache class to initialise its scheduler.
        // Creating a cache instance triggers static initialisation in most implementations.
        TTLCache<String, String> cache = new TTLCache<String, String>();

        // Access the private static scheduler field via reflection.
        Field schedulerField = TTLCache.class.getDeclaredField("scheduler");
        schedulerField.setAccessible(true);
        Object schedulerObj = schedulerField.get(null);
        assertNotNull("Scheduler should have been created during TTLCache initialisation", schedulerObj);
        assertTrue("Scheduler field should be a ScheduledExecutorService", schedulerObj instanceof ScheduledExecutorService);

        ScheduledExecutorService scheduler = (ScheduledExecutorService) schedulerObj;
        // The scheduler should be running (not shut down) before we invoke shutdown().
        assertFalse("Scheduler should be active before shutdown", scheduler.isShutdown());

        // Call the static shutdown method – it must not throw.
        TTLCache.shutdown();

        // After shutdown the scheduler must be marked as shut down.
        assertTrue("Scheduler should be shut down after TTLCache.shutdown()", scheduler.isShutdown());

        // A second call to shutdown should be a no‑op and also not throw.
        TTLCache.shutdown();
        assertTrue("Scheduler should remain shut down after a second shutdown call", scheduler.isShutdown());

        // Clean up reference.
        cache = null;
    }
}
