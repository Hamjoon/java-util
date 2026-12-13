package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.*;

public class ReflectionUtils_setConstructorCache_6_SUTest {

    @Test
    public void testSetConstructorCache() throws Exception {
        // ------------------------------------------------------------
        // 1. Create a custom cache and install it via the public API.
        // ------------------------------------------------------------
        Map<Object, Constructor<?>> customCache = new ConcurrentHashMap<>();
        ReflectionUtils.setConstructorCache(customCache);

        // ------------------------------------------------------------
        // 2. Locate the private static field that holds the cache.
        //    The field name may change across versions, so we first try the
        //    documented name and then fall back to a heuristic search.
        // ------------------------------------------------------------
        Field cacheField;
        try {
            // Most recent versions use this exact name.
            cacheField = ReflectionUtils.class.getDeclaredField("CONSTRUCTOR_CACHE");
        } catch (NoSuchFieldException ignored) {
            // Fallback: look for any static Map field whose name contains
            // the word "constructor" (case‑insensitive).
            cacheField = null;
            for (Field f : ReflectionUtils.class.getDeclaredFields()) {
                if (Map.class.isAssignableFrom(f.getType())
                        && f.getName().toLowerCase().contains("constructor")
                        && java.lang.reflect.Modifier.isStatic(f.getModifiers())) {
                    cacheField = f;
                    break;
                }
            }
        }

        assertNotNull("Unable to locate the constructor cache field inside ReflectionUtils", cacheField);
        cacheField.setAccessible(true);

        // ------------------------------------------------------------
        // 3. Verify that the static field now references the exact map
        //    we supplied (identity comparison, not just equality).
        // ------------------------------------------------------------
        Object fieldValue = cacheField.get(null); // static field → null instance
        assertSame("ReflectionUtils should store the exact map passed to setConstructorCache",
                customCache, fieldValue);
    }
}
