package com.cedarsoftware.util;

// com.cedarsoftware.util.TTLCache
// public static void shutdown()
import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.concurrent.ScheduledExecutorService;

public class TTLCache_shutdown_16_STest {

    @Test
    public void testShutdown() throws Exception {
        // Obtain the private static executor used by TTLCache (if any)
        Field execField = TTLCache.class.getDeclaredField("executor");
        execField.setAccessible(true);
        ScheduledExecutorService exec = (ScheduledExecutorService) execField.get(null);

        // If the executor has not been created yet, force its creation by instantiating a cache
        if (exec == null) {
            // The constructor arguments are not important for this test; any TTL will do
            new TTLCache<>(1000);
            exec = (ScheduledExecutorService) execField.get(null);
            assertNotNull("Executor should be created after a TTLCache instance is constructed", exec);
        }

        // Ensure the executor is running before we invoke shutdown
        assertFalse("Executor should be active before shutdown", exec.isShutdown());

        // First shutdown call – should terminate the executor without throwing
        TTLCache.shutdown();
        assertTrue("Executor must be shut down after TTLCache.shutdown()", exec.isShutdown());

        // Second shutdown call – must be idempotent and must not throw any exception
        TTLCache.shutdown();
        assertTrue("Executor must remain shut down after a second call to TTLCache.shutdown()", exec.isShutdown());
    }
}
