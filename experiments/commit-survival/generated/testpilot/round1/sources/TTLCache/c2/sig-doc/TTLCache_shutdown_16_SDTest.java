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
        // Obtain the private static scheduler used by TTLCache via reflection.
        Field schedulerField = TTLCache.class.getDeclaredField("scheduler");
        schedulerField.setAccessible(true);
        ScheduledExecutorService scheduler = (ScheduledExecutorService) schedulerField.get(null);

        // The scheduler should be alive before shutdown.
        assertNotNull("Scheduler should not be null before shutdown", scheduler);
        assertFalse("Scheduler should not be shut down before calling shutdown()", scheduler.isShutdown());

        // Call the method under test.
        TTLCache.shutdown();

        // After shutdown the scheduler must report being shut down.
        assertTrue("Scheduler should be shut down after calling shutdown()", scheduler.isShutdown());

        // Re‑invoke shutdown to ensure it is idempotent and does not throw.
        TTLCache.shutdown();
        assertTrue("Scheduler should remain shut down after a second shutdown call", scheduler.isShutdown());
    }
}
