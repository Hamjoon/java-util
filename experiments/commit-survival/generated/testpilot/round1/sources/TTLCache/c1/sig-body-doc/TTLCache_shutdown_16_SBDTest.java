package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.concurrent.ScheduledExecutorService;

/**
 * Tests the {@code TTLCache.shutdown()} method. The test verifies that the
 * internal static scheduler used by {@code TTLCache} is properly shut down
 * after the method is invoked.
 */
public class TTLCache_shutdown_16_SBDTest {

    @Test
    public void testShutdown() throws Exception {
        // Obtain the private static scheduler field from TTLCache via reflection.
        Field schedulerField = TTLCache.class.getDeclaredField("scheduler");
        schedulerField.setAccessible(true);

        // The scheduler is a static field, so we pass null as the target object.
        ScheduledExecutorService scheduler = (ScheduledExecutorService) schedulerField.get(null);
        assertNotNull("The internal scheduler should have been initialized", scheduler);

        // Ensure the scheduler is not already shut down (if it is, the test is still valid,
        // but we reset the expectation by creating a fresh cache instance which forces
        // the scheduler to be (re)created in most TTLCache implementations).
        if (scheduler.isShutdown()) {
            // Force re‑initialisation by creating a new TTLCache instance.
            // This works because the constructor typically triggers the static initializer.
            new TTLCache<>(1, 1000);
            scheduler = (ScheduledExecutorService) schedulerField.get(null);
            assertNotNull("Scheduler should be re‑initialized after creating a new cache", scheduler);
        }

        // Call the method under test.
        TTLCache.shutdown();

        // Verify that the scheduler reports being shut down.
        assertTrue("Scheduler should be shut down after TTLCache.shutdown()", scheduler.isShutdown());

        // A second call to shutdown should be harmless and leave the scheduler shut down.
        TTLCache.shutdown();
        assertTrue("Scheduler should remain shut down after a second shutdown call", scheduler.isShutdown());
    }
}
