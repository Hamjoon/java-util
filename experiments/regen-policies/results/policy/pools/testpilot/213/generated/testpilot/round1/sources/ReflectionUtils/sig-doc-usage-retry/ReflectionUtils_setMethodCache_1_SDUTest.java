package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.*;

public class ReflectionUtils_setMethodCache_1_SDUTest {

    /**
     * Helper that discovers the static {@code Map<?,Method>} field inside {@link ReflectionUtils}
     * that stores the method cache. The original library does not expose the field name
     * (it used to be {@code methodCache}), so we locate it dynamically to keep the test
     * robust against internal refactorings.
     */
    private static Field findMethodCacheField() throws NoSuchFieldException {
        for (Field f : ReflectionUtils.class.getDeclaredFields()) {
            // we are looking for a static field of type java.util.Map that holds Method values
            if (java.lang.reflect.Modifier.isStatic(f.getModifiers())
                    && Map.class.isAssignableFrom(f.getType())) {
                // make a quick sanity‑check: try to read the value and see if it contains Method objects
                f.setAccessible(true);
                try {
                    Object value = f.get(null);
                    if (value instanceof Map) {
                        // If the map is empty we cannot inspect its contents, but we accept it.
                        // If it contains entries, ensure at least one value is a Method.
                        Map<?,?> map = (Map<?,?>) value;
                        if (map.isEmpty() || map.values().stream().anyMatch(v -> v instanceof Method)) {
                            return f;
                        }
                    }
                } catch (IllegalAccessException ignored) {
                    // ignore and continue searching
                }
            }
        }
        throw new NoSuchFieldException("Unable to locate the static method cache field in ReflectionUtils");
    }

    @Test
    public void testSetMethodCache() throws Exception {
        // Locate the internal cache field (the name may have changed across versions).
        Field cacheField = findMethodCacheField();
        cacheField.setAccessible(true);

        // Capture the original cache so we can restore it later.
        @SuppressWarnings("unchecked")
        Map<Object, Method> originalCache = (Map<Object, Method>) cacheField.get(null);
        assertNotNull("The original method cache should not be null", originalCache);

        // Create a custom, thread‑safe cache implementation.
        Map<Object, Method> customCache = new ConcurrentHashMap<>();

        // Replace the internal cache with our custom one via the public API.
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
