package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;

import static org.junit.Assert.*;

public class TTLCache_shutdown_16_SDUTest {

    @Test
    public void testShutdown() throws Exception {
        // ------------------------------------------------------------
        // Locate the static scheduler / executor used by TTLCache.
        // ------------------------------------------------------------
        Field schedulerField = null;
        for (Field f : TTLCache.class.getDeclaredFields()) {
            if (Modifier.isStatic(f.getModifiers())) {
                Class<?> type = f.getType();
                if (ScheduledExecutorService.class.isAssignableFrom(type) ||
                    ExecutorService.class.isAssignableFrom(type)) {
                    schedulerField = f;
                    break;
                }
            }
        }
        assertNotNull("Unable to locate the static scheduler/executor field in TTLCache", schedulerField);
        schedulerField.setAccessible(true);

        Object schedulerObj = schedulerField.get(null);
        assertTrue("Scheduler field is not an ExecutorService", schedulerObj instanceof ExecutorService);
        ExecutorService executor = (ExecutorService) schedulerObj;

        // ------------------------------------------------------------
        // Ensure the executor is alive before shutdown.
        // ------------------------------------------------------------
        assertFalse("Executor should not be shut down before calling TTLCache.shutdown()", executor.isShutdown());

        // ------------------------------------------------------------
        // Call the static shutdown method.
        // ------------------------------------------------------------
        TTLCache.shutdown();

        // ------------------------------------------------------------
        // Verify that the executor reports being shut down.
        // ------------------------------------------------------------
        assertTrue("Executor should be shut down after calling TTLCache.shutdown()", executor.isShutdown());

        // ------------------------------------------------------------
        // A second call to shutdown must be a no‑op and must not throw.
        // ------------------------------------------------------------
        TTLCache.shutdown(); // should not throw any exception
    }
}
