package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.ScheduledExecutorService;
import java.lang.reflect.Field;

/**
 * Tests the static {@code TTLCache.shutdown()} method.
 *
 * The implementation of {@code TTLCache} uses a private static {@code ScheduledExecutorService}
 * (or a subclass) to schedule cleanup of expired entries.  The {@code shutdown()} method is
 * expected to shut down that executor.  This test uses reflection to locate the executor
 * field, invokes {@code shutdown()}, and then verifies that the executor reports being
 * shut down.  The test also verifies that calling {@code shutdown()} a second time does
 * not throw an exception.
 */
public class TTLCache_shutdown_16_STest {

    @Test
    public void testShutdown() throws Exception {
        // Locate the private static ScheduledExecutorService (or subclass) field inside TTLCache.
        Field executorField = null;
        for (Field f : TTLCache.class.getDeclaredFields()) {
            if (ScheduledExecutorService.class.isAssignableFrom(f.getType())) {
                executorField = f;
                break;
            }
        }
        assertNotNull("TTLCache should contain a ScheduledExecutorService field", executorField);
        executorField.setAccessible(true);

        // Grab the executor instance before shutdown.
        Object executorObj = executorField.get(null);
        assertNotNull("Executor should be instantiated before shutdown", executorObj);
        assertTrue("Executor field must be a ScheduledExecutorService",
                executorObj instanceof ScheduledExecutorService);
        ScheduledExecutorService executor = (ScheduledExecutorService) executorObj;

        // Ensure the executor is not already shut down.
        assertFalse("Executor should be running before shutdown", executor.isShutdown());

        // Call the method under test.
        TTLCache.shutdown();

        // After shutdown the executor must report being shut down.
        assertTrue("Executor should be shut down after TTLCache.shutdown()", executor.isShutdown());

        // Calling shutdown again must be a no‑op and must not throw.
        TTLCache.shutdown();

        // The executor should still be shut down.
        assertTrue("Executor should remain shut down after a second call to shutdown()", executor.isShutdown());
    }
}
