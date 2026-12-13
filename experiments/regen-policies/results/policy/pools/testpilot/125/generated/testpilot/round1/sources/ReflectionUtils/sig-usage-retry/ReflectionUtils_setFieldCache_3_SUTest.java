package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.*;

/**
 * Tests for {@link ReflectionUtils#setFieldCache(Map)}.
 *
 * The original test failed because the private static field that holds the cache
 * is not necessarily named {@code fieldCache} in every version of {@code ReflectionUtils}.
 * This version locates the cache field dynamically (first trying the expected name,
 * then falling back to the first {@code Map} field it can find) and verifies that
 * {@code setFieldCache} really replaces the internal cache instance.
 */
public class ReflectionUtils_setFieldCache_3_SUTest {

    @Test
    public void testSetFieldCache() throws Exception {
        // Arrange: create a custom cache instance
        Map<Object, Field> customCache = new ConcurrentHashMap<>();

        // Act: set the custom cache on ReflectionUtils
        ReflectionUtils.setFieldCache(customCache);

        // -----------------------------------------------------------------
        // Locate the internal cache field inside ReflectionUtils.
        // The field is expected to be a static Map, but its exact name may
        // differ between library versions.  We first try the documented name
        // "fieldCache" and, if that fails, fall back to the first static Map
        // field we can find.
        // -----------------------------------------------------------------
        Field cacheField;
        try {
            cacheField = ReflectionUtils.class.getDeclaredField("fieldCache");
        } catch (NoSuchFieldException e) {
            cacheField = Arrays.stream(ReflectionUtils.class.getDeclaredFields())
                    .filter(f -> Map.class.isAssignableFrom(f.getType()))
                    .filter(f -> java.lang.reflect.Modifier.isStatic(f.getModifiers()))
                    .findFirst()
                    .orElseThrow(() -> new AssertionError(
                            "Unable to locate the internal cache field in ReflectionUtils"));
        }
        cacheField.setAccessible(true);

        // Assert: the internal cache now points to the custom instance we supplied
        Object internalCache = cacheField.get(null);
        assertSame("ReflectionUtils should use the cache instance supplied via setFieldCache",
                customCache, internalCache);

        // Additional sanity check: modifications to the map are reflected through the internal reference
        Field dummyField = String.class.getDeclaredField("value");
        customCache.put(String.class, dummyField);

        @SuppressWarnings("unchecked")
        Map<Object, Field> retrievedCache = (Map<Object, Field>) cacheField.get(null);
        assertTrue("The internal cache should contain the entry we just added",
                retrievedCache.containsKey(String.class));
        assertEquals("The stored field must be the same as the one we put",
                dummyField, retrievedCache.get(String.class));
    }
}
