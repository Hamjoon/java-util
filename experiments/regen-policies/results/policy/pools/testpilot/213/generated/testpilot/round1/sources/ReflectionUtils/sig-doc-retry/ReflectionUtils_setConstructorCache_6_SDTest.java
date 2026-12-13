package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class ReflectionUtils_setConstructorCache_6_SDTest {

    @Test
    public void testSetConstructorCache() throws Exception {
        // Arrange: create a custom cache implementation
        Map<Object, Constructor<?>> customCache = new HashMap<>();

        // Act: set the custom cache on ReflectionUtils
        ReflectionUtils.setConstructorCache(customCache);

        // Assert: locate the static field inside ReflectionUtils that holds the cache.
        // The exact field name may differ between library versions, so we locate it
        // by type (Map) and modifiers (static) rather than by a hard‑coded name.
        Field cacheField = null;
        for (Field f : ReflectionUtils.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                // ensure it is a static field
                if ((f.getModifiers() & java.lang.reflect.Modifier.STATIC) != 0) {
                    cacheField = f;
                    break;
                }
            }
        }

        assertNotNull("Unable to locate the static Map field that stores the constructor cache in ReflectionUtils",
                cacheField);

        cacheField.setAccessible(true);
        Object actualCache = cacheField.get(null);

        assertSame("ReflectionUtils should use the cache instance supplied via setConstructorCache",
                customCache, actualCache);
    }
}
