package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.*;

public class ReflectionUtils_setMethodCache_1_SUTest {

    @Test
    public void testSetMethodCache() throws Exception {
        // Prepare a custom cache instance
        Map<Object, Method> customCache = new ConcurrentHashMap<>();

        // Invoke the method under test
        ReflectionUtils.setMethodCache(customCache);

        // Locate the private static field that holds the method cache inside ReflectionUtils.
        // The field name is not part of the public API, so we search for a static Map field.
        Field cacheField = null;
        for (Field f : ReflectionUtils.class.getDeclaredFields()) {
            if (java.lang.reflect.Modifier.isStatic(f.getModifiers())
                    && Map.class.isAssignableFrom(f.getType())) {
                // Heuristic: the field name usually contains "methodCache"
                if (f.getName().toLowerCase().contains("method") && f.getName().toLowerCase().contains("cache")) {
                    cacheField = f;
                    break;
                }
            }
        }

        // If the heuristic didn't find it, fall back to the first static Map field.
        if (cacheField == null) {
            for (Field f : ReflectionUtils.class.getDeclaredFields()) {
                if (java.lang.reflect.Modifier.isStatic(f.getModifiers())
                        && Map.class.isAssignableFrom(f.getType())) {
                    cacheField = f;
                    break;
                }
            }
        }

        assertNotNull("Unable to locate the internal method cache field in ReflectionUtils", cacheField);
        cacheField.setAccessible(true);

        // Verify that the internal cache reference is exactly the map we supplied.
        Object internalCache = cacheField.get(null);
        assertSame("ReflectionUtils should store the exact map instance passed to setMethodCache", customCache, internalCache);

        // Change the cache to a new instance and verify the update works as well.
        Map<Object, Method> anotherCache = new ConcurrentHashMap<>();
        ReflectionUtils.setMethodCache(anotherCache);
        Object updatedCache = cacheField.get(null);
        assertSame("ReflectionUtils should replace the cache with the new map instance", anotherCache, updatedCache);
    }
}
