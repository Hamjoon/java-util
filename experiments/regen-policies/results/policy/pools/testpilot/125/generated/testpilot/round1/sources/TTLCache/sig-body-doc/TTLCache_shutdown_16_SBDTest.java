package com.cedarsoftware.util;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.concurrent.ScheduledExecutorService;

/**
 * Tests the {@code TTLCache.shutdown()} static method.
 */
public class TTLCache_shutdown_16_SBDTest {

    @Test
    public void testShutdown() throws Exception {
        // Force the TTLCache to initialise its internal scheduler by creating a cache instance.
        TTLCache<String, String> cache = new TTLCache<>(1000L); // 1‑second TTL (value not important)
        cache.put("key", "value");

        // Obtain the private static scheduler field via reflection.
        Field schedulerField = TTLCache.class.getDeclaredField("scheduler");
        schedulerField.setAccessible(true);
        Object schedulerObj = schedulerField.get(null); // static field, so instance is null
        assertNotNull("Scheduler should have been initialised", schedulerObj);
        assertTrue("Scheduler should be a ScheduledExecutorService",
                schedulerObj instanceof ScheduledExecutorService);
        ScheduledExecutorService scheduler = (ScheduledExecutorService) schedulerObj;

        // Ensure the scheduler is not already shut down.
        assertFalse("Scheduler should be running before shutdown", scheduler.isShutdown());

        // Call the method under test.
        TTLCache.shutdown();

        // Verify that the scheduler has been shut down.
        assertTrue("Scheduler should be shut down after TTLCache.shutdown()", scheduler.isShutdown());

        // Calling shutdown again must be safe and leave the scheduler shut down.
        TTLCache.shutdown();
        assertTrue("Scheduler should remain shut down after a second call to shutdown()", scheduler.isShutdown());
    }
}
