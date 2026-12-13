package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.HashMap;

/**
 * Tests for {@link ReflectionUtils#setMethodCache(Map)}.
 */
public class ReflectionUtils_setMethodCache_1_SDTest {

    @Test
    public void testSetMethodCache() throws Exception {
        // Preserve the original cache so we can restore it after the test.
        Field cacheField = ReflectionUtils.class.getDeclaredField("methodCache");
        cacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Method> originalCache = (Map<Object, Method>) cacheField.get(null);

        // Create a new custom cache instance.
        Map<Object, Method> customCache = new HashMap<>();

        try {
            // Invoke the method under test.
            ReflectionUtils.setMethodCache(customCache);

            // Verify that the static field now references the custom cache.
            @SuppressWarnings("unchecked")
            Map<Object, Method> afterSet = (Map<Object, Method>) cacheField.get(null);
            assertSame("ReflectionUtils.methodCache should be replaced by the custom cache",
                       customCache, afterSet);
        } finally {
            // Restore the original cache to avoid side‑effects for other tests.
            ReflectionUtils.setMethodCache(originalCache);
        }
    }
}
