package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.concurrent.ScheduledExecutorService;

/**
 * Tests the {@code TTLCache.shutdown()} method.
 */
public class TTLCache_shutdown_16_SBDTest {

    @Test
    public void testShutdown() throws Exception {
        // Obtain the private static scheduler field from TTLCache via reflection.
        Field schedulerField = TTLCache.class.getDeclaredField("scheduler");
        schedulerField.setAccessible(true);
        ScheduledExecutorService scheduler = (ScheduledExecutorService) schedulerField.get(null);

        // The scheduler must exist for the test to be meaningful.
        assertNotNull("TTLCache's scheduler should not be null", scheduler);

        // If the scheduler is already shut down (e.g., from a previous test), we still
        // invoke shutdown to ensure the method can be called safely multiple times.
        TTLCache.shutdown();

        // Verify that the scheduler reports being shut down.
        assertTrue("Scheduler should be shut down after TTLCache.shutdown()", scheduler.isShutdown());
    }
}
