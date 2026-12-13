package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class ReflectionUtils_setConstructorCache_6_SUTest {

    @Test
    public void testSetConstructorCache() throws Exception {
        // Prepare a custom cache instance
        Map<Object, Constructor<?>> customCache = new ConcurrentHashMap<>();

        // Invoke the method under test
        ReflectionUtils.setConstructorCache(customCache);

        // Use reflection to locate the static field that holds the constructor cache.
        // The field name is not part of the public API, so we search for a static
        // field of type Map in ReflectionUtils.
        Field cacheField = null;
        for (Field f : ReflectionUtils.class.getDeclaredFields()) {
            if (java.lang.reflect.Modifier.isStatic(f.getModifiers())
                    && Map.class.isAssignableFrom(f.getType())) {
                // Heuristic: the field should be of type Map and likely named
                // something containing "constructor". Prefer that if possible.
                if (f.getName().toLowerCase().contains("constructor")) {
                    cacheField = f;
                    break;
                } else if (cacheField == null) {
                    // fallback to first matching Map field
                    cacheField = f;
                }
            }
        }

        assertNotNull("Could not locate the static constructor cache field in ReflectionUtils", cacheField);
        cacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Constructor<?>> actualCache = (Map<Object, Constructor<?>>) cacheField.get(null);

        // Verify that the cache set via the public API is the same instance we supplied.
        assertSame("ReflectionUtils should store the exact map instance passed to setConstructorCache",
                customCache, actualCache);
    }
}
