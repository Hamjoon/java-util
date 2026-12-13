package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Map;
import java.util.HashMap;

/**
 * Tests for {@link ReflectionUtils#setMethodCache(Map)}.
 *
 * The original test accessed a field named {@code methodCache} directly.
 * In newer versions of {@code ReflectionUtils} the field name has changed
 * (or the field is generated dynamically), causing a {@code NoSuchFieldException}.
 *
 * This fixed test discovers the static {@code Map} field used for the cache
 * via reflection, making the test robust against field‑name changes.
 */
public class ReflectionUtils_setMethodCache_1_SDTest {

    @Test
    public void testSetMethodCache() throws Exception {
        // Locate the static Map field that holds the method cache.
        Field cacheField = null;
        for (Field f : ReflectionUtils.class.getDeclaredFields()) {
            if (Modifier.isStatic(f.getModifiers()) && Map.class.isAssignableFrom(f.getType())) {
                cacheField = f;
                break;
            }
        }
        assertNotNull("Unable to locate the static Map field used for the method cache in ReflectionUtils", cacheField);
        cacheField.setAccessible(true);

        // Preserve the original cache so we can restore it after the test.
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
