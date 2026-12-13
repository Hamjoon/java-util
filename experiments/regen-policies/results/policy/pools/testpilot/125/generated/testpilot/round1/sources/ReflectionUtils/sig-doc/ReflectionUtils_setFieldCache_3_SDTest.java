package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;
import java.lang.reflect.Field;

/**
 * Tests for {@link ReflectionUtils#setFieldCache(Map)}.
 */
public class ReflectionUtils_setFieldCache_3_SDTest {

    @Test
    public void testSetFieldCache() throws Exception {
        // Prepare a custom cache implementation
        Map<Object, Field> customCache = new HashMap<>();

        // Invoke the method under test
        ReflectionUtils.setFieldCache(customCache);

        // Use reflection to obtain the private static cache field inside ReflectionUtils
        // The field is expected to be of type Map and named "fieldCache" (the typical name used in the library).
        Field cacheField;
        try {
            cacheField = ReflectionUtils.class.getDeclaredField("fieldCache");
        } catch (NoSuchFieldException e) {
            // If the expected name does not exist, fall back to searching any static Map field.
            cacheField = null;
            for (Field f : ReflectionUtils.class.getDeclaredFields()) {
                if (Map.class.isAssignableFrom(f.getType()) && java.lang.reflect.Modifier.isStatic(f.getModifiers())) {
                    cacheField = f;
                    break;
                }
            }
            assertNotNull("Unable to locate the internal field cache in ReflectionUtils", cacheField);
        }

        cacheField.setAccessible(true);
        Object internalCache = cacheField.get(null); // static field, so instance is null

        // Verify that the internal cache is exactly the instance we supplied
        assertSame("ReflectionUtils should store the supplied cache instance", customCache, internalCache);

        // Verify that a second call replaces the cache with a new instance
        Map<Object, Field> secondCache = new HashMap<>();
        ReflectionUtils.setFieldCache(secondCache);
        Object internalCacheAfterSecondSet = cacheField.get(null);
        assertSame("ReflectionUtils should replace the cache with the new instance", secondCache, internalCacheAfterSecondSet);
        assertNotSame("The cache instance should have changed after the second set", customCache, internalCacheAfterSecondSet);
    }
}
