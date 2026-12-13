package com.cedarsoftware.util;

// com.cedarsoftware.util.TTLCache
// public static void shutdown()
import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.concurrent.ScheduledExecutorService;

/**
 * Fixed test for {@link TTLCache#shutdown()}.
 *
 * The original test failed because the internal executor field in {@code TTLCache}
 * is not named {@code executor}.  This version discovers the executor field
 * reflectively (trying a few common names and finally falling back to any
 * {@code ScheduledExecutorService} field) and then verifies that {@code shutdown()}
 * behaves correctly and is idempotent.
 */
public class TTLCache_shutdown_16_STest {

    /**
     * Retrieves the static {@link ScheduledExecutorService} used by {@link TTLCache}.
     *
     * @return the executor (never {@code null})
     * @throws Exception if the executor cannot be located or accessed
     */
    private static ScheduledExecutorService getExecutor() throws Exception {
        // Try the historically‑used names first.
        String[] possibleNames = {"executor", "scheduler", "executorService", "scheduledExecutor"};
        Field execField = null;

        for (String name : possibleNames) {
            try {
                execField = TTLCache.class.getDeclaredField(name);
                break;
            } catch (NoSuchFieldException ignored) {
                // try the next name
            }
        }

        // If none of the known names matched, look for any static field of the right type.
        if (execField == null) {
            for (Field f : TTLCache.class.getDeclaredFields()) {
                if (ScheduledExecutorService.class.isAssignableFrom(f.getType())
                        && java.lang.reflect.Modifier.isStatic(f.getModifiers())) {
                    execField = f;
                    break;
                }
            }
        }

        assertNotNull("Could not locate the ScheduledExecutorService field inside TTLCache", execField);
        execField.setAccessible(true);
        return (ScheduledExecutorService) execField.get(null);
    }

    @Test
    public void testShutdown() throws Exception {
        // Ensure the executor exists – creating a cache forces its lazy initialisation.
        ScheduledExecutorService exec = getExecutor();
        if (exec == null) {
            new TTLCache<>(1000);               // any TTL value is fine
            exec = getExecutor();
            assertNotNull("Executor should be created after a TTLCache instance is constructed", exec);
        }

        // Verify the executor is alive before we shut it down.
        assertFalse("Executor should be active before shutdown", exec.isShutdown());

        // First shutdown – should terminate the executor without throwing.
        TTLCache.shutdown();
        assertTrue("Executor must be shut down after TTLCache.shutdown()", exec.isShutdown());

        // Second shutdown – must be idempotent and must not throw any exception.
        TTLCache.shutdown();
        assertTrue("Executor must remain shut down after a second call to TTLCache.shutdown()", exec.isShutdown());
    }
}
