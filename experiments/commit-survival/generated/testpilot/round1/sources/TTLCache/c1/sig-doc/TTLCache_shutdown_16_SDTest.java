package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.concurrent.ScheduledExecutorService;

/**
 * Tests the {@code TTLCache.shutdown()} method. The test verifies that the
 * internal shared scheduler is properly shut down after the call.
 */
public class TTLCache_shutdown_16_SDTest {

    @Test
    public void testShutdown() throws Exception {
        // -----------------------------------------------------------------
        // 1. Force the TTLCache to initialise its internal scheduler.
        //    Creating a cache and performing a put triggers the lazy
        //    creation of the shared ScheduledExecutorService.
        // -----------------------------------------------------------------
        TTLCache<String, String> cache = new TTLCache<>(1000L); // 1‑second TTL
        cache.put("key", "value");

        // -----------------------------------------------------------------
        // 2. Obtain the private static scheduler field via reflection.
        // -----------------------------------------------------------------
        Field schedulerField = TTLCache.class.getDeclaredField("scheduler");
        schedulerField.setAccessible(true);
        Object schedulerObj = schedulerField.get(null);
        assertNotNull("Scheduler should have been initialised", schedulerObj);
        assertTrue("Scheduler should be a ScheduledExecutorService",
                schedulerObj instanceof ScheduledExecutorService);
        ScheduledExecutorService scheduler = (ScheduledExecutorService) schedulerObj;

        // The scheduler must be alive before shutdown.
        assertFalse("Scheduler should not be shut down before calling shutdown()", scheduler.isShutdown());

        // -----------------------------------------------------------------
        // 3. Call the shutdown method under test.
        // -----------------------------------------------------------------
        TTLCache.shutdown();

        // -----------------------------------------------------------------
        // 4. Verify that the scheduler is now shut down (or terminated).
        // -----------------------------------------------------------------
        assertTrue("Scheduler should be shut down after calling TTLCache.shutdown()",
                scheduler.isShutdown() || scheduler.isTerminated());

        // -----------------------------------------------------------------
        // 5. Ensure that a second call to shutdown does not throw an
        //    exception and leaves the scheduler in a shut‑down state.
        // -----------------------------------------------------------------
        TTLCache.shutdown(); // second invocation – should be a no‑op
        assertTrue("Scheduler should remain shut down after a second shutdown call",
                scheduler.isShutdown() || scheduler.isTerminated());
    }
}
