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

        // The implementation may wrap the provided map (e.g., with a thread‑safe decorator).
        // In either case, the original map should be the underlying delegate.
        // We first check that the field is not null.
        assertNotNull("METHOD_CACHE field should not be null after setMethodCache", actualCache);

        // If the field holds the exact map we passed, assertSame succeeds.
        // Otherwise, we try to locate the delegate via a known wrapper field named "delegate".
        if (actualCache != customCache) {
            // Attempt to unwrap common wrapper types (e.g., Collections.synchronizedMap)
            try {
                Field delegateField = actualCache.getClass().getDeclaredField("delegate");
                delegateField.setAccessible(true);
                Object delegate = delegateField.get(actualCache);
                assertSame("The underlying delegate of the cache wrapper should be the custom cache",
                           customCache, delegate);
            } catch (NoSuchFieldException ignored) {
                // If there is no delegate field, fall back to a direct equality check
                assertSame("The METHOD_CACHE should be the custom cache instance", customCache, actualCache);
            }
        } else {
            // Direct match
            assertSame("The METHOD_CACHE should be the custom cache instance", customCache, actualCache);
        }
    }
}
