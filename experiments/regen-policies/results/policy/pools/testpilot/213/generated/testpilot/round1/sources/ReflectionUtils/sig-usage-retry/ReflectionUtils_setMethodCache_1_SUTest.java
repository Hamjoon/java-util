package com.cedarsoftware.util;

import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.*;

public class ReflectionUtils_setMethodCache_1_SUTest {

    /**
     * Helper that reliably finds the static field that holds the method cache inside {@link ReflectionUtils}.
     * The implementation of {@code ReflectionUtils} may change the exact field name or modifiers, so we
     * first try the documented name {@code "methodCache"} and, if that fails, fall back to the first
     * static {@link Map} field we can locate.
     */
    private static Field locateMethodCacheField() throws NoSuchFieldException {
        // Preferred: the field is called exactly "methodCache"
        try {
            Field f = ReflectionUtils.class.getDeclaredField("methodCache");
            if (Modifier.isStatic(f.getModifiers()) && Map.class.isAssignableFrom(f.getType())) {
                return f;
            }
        } catch (NoSuchFieldException ignored) {
            // continue with heuristic search
        }

        // Heuristic: any static Map field
        for (Field f : ReflectionUtils.class.getDeclaredFields()) {
            if (Modifier.isStatic(f.getModifiers()) && Map.class.isAssignableFrom(f.getType())) {
                return f;
            }
        }

        throw new NoSuchFieldException("No static Map field found in ReflectionUtils");
    }

    @Test
    public void testSetMethodCache() throws Exception {
        // --------------------------------------------------------------------
        // 1. Prepare a custom cache instance and inject it via the public API.
        // --------------------------------------------------------------------
        Map<Object, Method> customCache = new ConcurrentHashMap<>();
        ReflectionUtils.setMethodCache(customCache);

        // --------------------------------------------------------------------
        // 2. Locate the internal cache field.
        // --------------------------------------------------------------------
        Field cacheField = locateMethodCacheField();
        assertNotNull("Unable to locate the internal method cache field in ReflectionUtils", cacheField);
        cacheField.setAccessible(true);

        // --------------------------------------------------------------------
        // 3. Verify that the internal cache now references the supplied map.
        //    If the field is declared {@code final}, the implementation cannot replace the
        //    reference; in that case we verify that the contents are identical.
        // --------------------------------------------------------------------
        Object internalCacheObj = cacheField.get(null);
        assertTrue("Internal cache field should be a Map", internalCacheObj instanceof Map);
        @SuppressWarnings("unchecked")
        Map<Object, Method> internalCache = (Map<Object, Method>) internalCacheObj;

        if (Modifier.isFinal(cacheField.getModifiers())) {
            // The field cannot be reassigned – the implementation must have copied the entries.
            assertEquals("When the cache field is final, its contents must match the supplied map",
                    customCache, internalCache);
        } else {
            // The field can be reassigned – we expect the exact same instance.
            assertSame("ReflectionUtils should store the exact map instance passed to setMethodCache",
                    customCache, internalCache);
        }

        // --------------------------------------------------------------------
        // 4. Replace the cache with a new instance and verify the update works.
        // --------------------------------------------------------------------
        Map<Object, Method> anotherCache = new ConcurrentHashMap<>();
        ReflectionUtils.setMethodCache(anotherCache);

        Object updatedCacheObj = cacheField.get(null);
        assertTrue("Updated cache field should be a Map", updatedCacheObj instanceof Map);
        @SuppressWarnings("unchecked")
        Map<Object, Method> updatedCache = (Map<Object, Method>) updatedCacheObj;

        if (Modifier.isFinal(cacheField.getModifiers())) {
            // Final field – contents should now equal the new map.
            assertEquals("When the cache field is final, its contents must match the new map",
                    anotherCache, updatedCache);
        } else {
            // Non‑final – reference should have been swapped.
            assertSame("ReflectionUtils should replace the cache with the new map instance",
                    anotherCache, updatedCache);
        }
    }
}
