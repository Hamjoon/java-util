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
 *
 * The original test failed with {@code NoSuchFieldException: executor} because the
 * internal executor field name is not guaranteed to be {@code executor}.  This
 * version discovers the field reflectively by looking for any static field of
 * type {@link ExecutorService} declared in {@link TTLCache}.
 */
public class TTLCache_shutdown_16_STest {

    /**
     * Finds the first static field of type {@link ExecutorService} declared in {@link TTLCache}.
     *
     * @return the {@link Field} representing the executor, or {@code null} if none is found.
     */
    private static Field findExecutorField() {
        for (Field f : TTLCache.class.getDeclaredFields()) {
            if (ExecutorService.class.isAssignableFrom(f.getType())
                && java.lang.reflect.Modifier.isStatic(f.getModifiers())) {
                f.setAccessible(true);
                return f;
            }
        }
        return null;
    }

    @Test
    public void testShutdown() throws Exception {
        // Arrange: create a cache instance to trigger creation of the internal executor.
        TTLCache<String, String> cache = new TTLCache<>(100L); // TTL of 100 ms (value not important)
        cache.put("key", "value");
        assertEquals("value", cache.get("key")); // sanity check that the cache works

        // Act: shut down the TTLCache's internal executor.
        TTLCache.shutdown();

        // Assert: locate the executor field (if any) and verify its state.
        Field execField = findExecutorField();
        assertNotNull("TTLCache should contain a static ExecutorService field", execField);

        Object execObj = execField.get(null); // static field, so instance is null

        // The executor may be cleared (null) after shutdown, or it may remain but be shut down.
        if (execObj == null) {
            // Acceptable – the implementation may null‑out the reference after shutdown.
            // No further checks needed.
        } else {
            assertTrue("Executor field should be an instance of ExecutorService",
                    execObj instanceof ExecutorService);
            ExecutorService exec = (ExecutorService) execObj;
            assertTrue("ExecutorService should be shut down after calling TTLCache.shutdown()",
                    exec.isShutdown());
        }

        // Additional sanity: calling shutdown again must not throw an exception.
        TTLCache.shutdown();
    }
}
