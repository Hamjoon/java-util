package com.cedarsoftware.util;

import com.cedarsoftware.util.TTLCache;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.concurrent.ExecutorService;

/**
 * Tests the static {@code shutdown()} method of {@link TTLCache}.
 * The test forces the internal executor to be created by instantiating a cache,
 * then invokes {@code shutdown()} and verifies that the executor is indeed shut down.
 */
public class TTLCache_shutdown_16_STest {

    @Test
    public void testShutdown() throws Exception {
        // Arrange: create a cache instance to trigger creation of the internal executor.
        TTLCache<String, String> cache = new TTLCache<>(100L); // TTL of 100 ms (value not important)
        cache.put("key", "value");
        assertEquals("value", cache.get("key")); // sanity check that the cache works

        // Act: shut down the TTLCache's internal executor.
        TTLCache.shutdown();

        // Assert: the internal executor should be present and shut down.
        Field execField = TTLCache.class.getDeclaredField("executor");
        execField.setAccessible(true);
        Object execObj = execField.get(null); // static field, so instance is null
        assertNotNull("Executor field should not be null after shutdown", execObj);
        assertTrue("Executor should be an instance of ExecutorService",
                execObj instanceof ExecutorService);
        ExecutorService exec = (ExecutorService) execObj;
        assertTrue("ExecutorService should be shut down after calling TTLCache.shutdown()", exec.isShutdown());

        // Additional sanity: calling shutdown again must not throw an exception.
        TTLCache.shutdown();
    }
}
