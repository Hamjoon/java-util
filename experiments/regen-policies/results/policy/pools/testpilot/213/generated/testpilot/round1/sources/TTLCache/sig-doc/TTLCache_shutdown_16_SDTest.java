package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;

/**
 * Tests the {@code TTLCache.shutdown()} method.
 */
public class TTLCache_shutdown_16_SDTest {

    @Test
    public void testShutdown() throws Exception {
        // Obtain the private static scheduler field from TTLCache
        Field schedulerField = TTLCache.class.getDeclaredField("scheduler");
        schedulerField.setAccessible(true);

        // Preserve the original scheduler (if any) so we can restore it after the test
        Object originalScheduler = schedulerField.get(null);

        // Create a fresh scheduler that we control
        ScheduledExecutorService freshScheduler = Executors.newSingleThreadScheduledExecutor();
        schedulerField.set(null, freshScheduler);

        try {
            // Invoke the method under test
            TTLCache.shutdown();

            // Verify that the scheduler we supplied has been shut down
            assertTrue("Scheduler should be shut down after TTLCache.shutdown()",
                    freshScheduler.isShutdown() || freshScheduler.isTerminated());
        } finally {
            // Restore the original scheduler to avoid side‑effects for other tests
            schedulerField.set(null, originalScheduler);
        }
    }
}
