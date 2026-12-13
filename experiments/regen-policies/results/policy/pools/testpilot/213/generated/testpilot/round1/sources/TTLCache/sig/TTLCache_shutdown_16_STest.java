package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.concurrent.ScheduledExecutorService;

/**
 * Tests the static {@code TTLCache.shutdown()} method. The method is expected to
 * shut down the internal cleanup executor used by all TTLCache instances.
 */
public class TTLCache_shutdown_16_STest {

    @Test
    public void testShutdown() throws Exception {
        // Create a cache with a short TTL and cleanup interval so that the internal
        // executor is definitely created.
        TTLCache<String, String> cache = new TTLCache<>(1000L, 100L);
        cache.put("k1", "v1");

        // Obtain the private executor field via reflection.
        Field execField = TTLCache.class.getDeclaredField("executor");
        execField.setAccessible(true);
        ScheduledExecutorService executor = (ScheduledExecutorService) execField.get(null); // static field

        // The executor should be alive before shutdown.
        assertNotNull("Executor should have been created", executor);
        assertFalse("Executor should not be shut down before calling shutdown()", executor.isShutdown());

        // Invoke the static shutdown method.
        TTLCache.shutdown();

        // After shutdown the executor must report being shut down.
        assertTrue("Executor should be shut down after calling TTLCache.shutdown()", executor.isShutdown());

        // Verify that the cache no longer accepts new entries (optional, based on implementation).
        // Some implementations simply stop the cleanup thread but still allow puts;
        // we only assert that no exception is thrown here.
        cache.put("k2", "v2");
        assertEquals("v2", cache.get("k2"));
    }
}
