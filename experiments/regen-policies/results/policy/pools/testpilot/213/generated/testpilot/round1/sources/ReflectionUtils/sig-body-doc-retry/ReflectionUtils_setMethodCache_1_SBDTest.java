package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ReflectionUtils_setMethodCache_1_SBDTest {

    @Test
    public void testSetMethodCache() throws Exception {
        // Prepare a custom cache instance
        Map<Object, Method> customCache = new HashMap<>();

        // Invoke the method under test
        ReflectionUtils.setMethodCache(customCache);

        // Use reflection to obtain the private static field that holds the cache
        Field cacheField = ReflectionUtils.class.getDeclaredField("METHOD_CACHE");
        cacheField.setAccessible(true);
        Object actualCache = cacheField.get(null);

        // The field must be non‑null
        assertNotNull("METHOD_CACHE field should not be null after setMethodCache", actualCache);

        // If the field holds the exact map we passed, we are done.
        if (actualCache == customCache) {
            assertSame("The METHOD_CACHE should be the custom cache instance", customCache, actualCache);
            return;
        }

        // Otherwise the implementation may have wrapped the map (e.g., Collections.synchronizedMap).
        // Try to locate the underlying delegate by inspecting fields of the wrapper.
        Object delegate = null;
        for (Field f : actualCache.getClass().getDeclaredFields()) {
            // Look for a field whose type is assignable from Map
            if (Map.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                delegate = f.get(actualCache);
                break;
            }
        }

        if (delegate != null) {
            assertSame("The underlying delegate of the cache wrapper should be the custom cache",
                       customCache, delegate);
        } else {
            // As a last resort fall back to a direct equality check (will fail if we cannot unwrap)
            assertSame("The METHOD_CACHE should be the custom cache instance", customCache, actualCache);
        }
    }
}
