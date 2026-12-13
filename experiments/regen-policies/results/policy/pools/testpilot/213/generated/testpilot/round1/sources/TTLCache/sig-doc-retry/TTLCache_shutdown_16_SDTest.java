package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;

import static org.junit.Assert.assertTrue;

/**
 * Tests the {@code TTLCache.shutdown()} method.
 *
 * The original test failed because {@code TTLCache.scheduler} is declared
 * {@code private static final}.  Setting a {@code final} static field via
 * reflection requires removing the {@code final} modifier first.  This
 * version does exactly that, then restores the original value after the
 * test finishes.
 */
public class TTLCache_shutdown_16_SDTest {

    @Test
    public void testShutdown() throws Exception {
        // Obtain the private static final scheduler field from TTLCache
        Field schedulerField = TTLCache.class.getDeclaredField("scheduler");
        schedulerField.setAccessible(true);

        // Remove the final modifier so we can replace the field value
        Field modifiersField = Field.class.getDeclaredField("modifiers");
        modifiersField.setAccessible(true);
        modifiersField.setInt(schedulerField, schedulerField.getModifiers() & ~Modifier.FINAL);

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
            // Restore the original scheduler (or null) to avoid side‑effects for other tests
            schedulerField.set(null, originalScheduler);
        }
    }
}
