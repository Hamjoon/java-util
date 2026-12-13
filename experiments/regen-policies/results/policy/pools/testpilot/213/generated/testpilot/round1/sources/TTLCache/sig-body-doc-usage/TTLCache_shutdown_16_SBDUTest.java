package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.concurrent.ScheduledExecutorService;

/**
 * Tests the static {@code TTLCache.shutdown()} method.
 */
public class TTLCache_shutdown_16_SBDUTest {

    @Test
    public void testShutdown() throws Exception {
        // Force the static scheduler to be created by instantiating a cache.
        // The concrete generic types are irrelevant for this test.
        new TTLCache<>(1000);

        // Obtain the private static scheduler field via reflection.
        Field schedulerField = TTLCache.class.getDeclaredField("scheduler");
        schedulerField.setAccessible(true);
        Object schedulerObj = schedulerField.get(null);

        // Verify that the scheduler exists and is of the expected type.
        assertNotNull("Scheduler should have been initialized", schedulerObj);
        assertTrue("Scheduler should be a ScheduledExecutorService",
                schedulerObj instanceof ScheduledExecutorService);

        ScheduledExecutorService scheduler = (ScheduledExecutorService) schedulerObj;

        // If the scheduler is already shut down (e.g., from a previous test run),
        // the call to shutdown() must be safe and leave it in the shut‑down state.
        // Otherwise, invoke the method and verify the state changes to shut down.
        if (!scheduler.isShutdown()) {
            TTLCache.shutdown();
            assertTrue("Scheduler must be shut down after TTLCache.shutdown()", scheduler.isShutdown());
        } else {
            // Ensure calling shutdown again does not throw and the state remains shut down.
            TTLCache.shutdown();
            assertTrue("Scheduler should remain shut down after repeated shutdown calls", scheduler.isShutdown());
        }
    }
}
