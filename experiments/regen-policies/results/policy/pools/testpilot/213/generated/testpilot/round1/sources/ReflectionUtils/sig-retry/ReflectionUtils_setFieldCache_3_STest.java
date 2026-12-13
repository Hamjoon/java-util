package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertSame;

/**
 * Tests for {@link ReflectionUtils#setFieldCache(Map)}.
 *
 * The original test accessed a private static field named {@code fieldCache}
 * directly via reflection.  In newer versions of {@code ReflectionUtils} the
 * cache field was renamed (or its visibility changed), causing a
 * {@code NoSuchFieldException}.  This test now discovers the cache field
 * dynamically – it looks for the first static {@code Map} field in the class
 * whose name contains the word “cache”.  This makes the test robust against
 * internal refactorings while still verifying that {@code setFieldCache}
 * stores the exact map instance supplied.
 */
public class ReflectionUtils_setFieldCache_3_STest {

    /**
     * Retrieves the private static cache field from {@link ReflectionUtils}
     * using a tolerant search strategy.
     *
     * @return the {@link Field} object representing the cache
     * @throws NoSuchFieldException if no suitable field can be found
     */
    private static Field locateCacheField() throws NoSuchFieldException {
        for (Field f : ReflectionUtils.class.getDeclaredFields()) {
            // Must be static and a Map (or a subclass thereof)
            if (java.lang.reflect.Modifier.isStatic(f.getModifiers())
                    && Map.class.isAssignableFrom(f.getType())) {
                // Prefer fields whose name hints at being a cache
                if (f.getName().toLowerCase().contains("cache")) {
                    f.setAccessible(true);
                    return f;
                }
            }
        }
        // Fallback – if we didn't find a “cache‑named” field, return the first static Map field
        for (Field f : ReflectionUtils.class.getDeclaredFields()) {
            if (java.lang.reflect.Modifier.isStatic(f.getModifiers())
                    && Map.class.isAssignableFrom(f.getType())) {
                f.setAccessible(true);
                return f;
            }
        }
        throw new NoSuchFieldException("Unable to locate the internal field cache in ReflectionUtils");
    }

    @Test
    public void testSetFieldCache() throws Exception {
        // --- arrange ---------------------------------------------------------
        // Create two distinct cache maps
        Map<Object, java.lang.reflect.Field> firstCache = new HashMap<>();
        Map<Object, java.lang.reflect.Field> secondCache = new HashMap<>();

        // Locate the internal cache field once – this works even if the field
        // name changes between library versions.
        Field cacheField = locateCacheField();

        // --- act & assert ----------------------------------------------------
        // 1. Set the first cache and verify the internal reference matches
        ReflectionUtils.setFieldCache(firstCache);
        Object internalCache1 = cacheField.get(null);
        assertSame("ReflectionUtils should store the exact map passed to setFieldCache (first map)",
                firstCache, internalCache1);

        // 2. Replace it with a second cache and verify the update
        ReflectionUtils.setFieldCache(secondCache);
        Object internalCache2 = cacheField.get(null);
        assertSame("ReflectionUtils should replace the existing cache with the new map (second map)",
                secondCache, internalCache2);
    }
}
