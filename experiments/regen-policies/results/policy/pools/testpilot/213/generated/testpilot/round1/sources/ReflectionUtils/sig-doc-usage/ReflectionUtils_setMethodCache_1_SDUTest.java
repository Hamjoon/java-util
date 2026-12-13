package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.*;

public class ReflectionUtils_setMethodCache_1_SDUTest {

    @Test
    public void testSetMethodCache() throws Exception {
        // Access the private static field that holds the method cache.
        Field cacheField = ReflectionUtils.class.getDeclaredField("methodCache");
        cacheField.setAccessible(true);

        // Capture the original cache so we can restore it later.
        @SuppressWarnings("unchecked")
        Map<Object, Method> originalCache = (Map<Object, Method>) cacheField.get(null);
        assertNotNull("The original method cache should not be null", originalCache);

        // Create a custom, thread‑safe cache implementation.
        Map<Object, Method> customCache = new ConcurrentHashMap<>();

        // Replace the internal cache with our custom one.
        ReflectionUtils.setMethodCache(customCache);

        // Verify that the static field now references the custom cache instance.
        @SuppressWarnings("unchecked")
        Map<Object, Method> afterCache = (Map<Object, Method>) cacheField.get(null);
        assertSame("ReflectionUtils should use the custom cache after setMethodCache()", customCache, afterCache);

        // Put a dummy entry into the custom cache and ensure it is visible through the static field.
        Method toStringMethod = String.class.getMethod("toString");
        customCache.put("dummyKey", toStringMethod);
        assertSame("Entry added to the custom cache must be retrievable via the internal reference",
                toStringMethod, afterCache.get("dummyKey"));

        // Clean up: restore the original cache to avoid side effects for other tests.
        ReflectionUtils.setMethodCache(originalCache);
    }
}
