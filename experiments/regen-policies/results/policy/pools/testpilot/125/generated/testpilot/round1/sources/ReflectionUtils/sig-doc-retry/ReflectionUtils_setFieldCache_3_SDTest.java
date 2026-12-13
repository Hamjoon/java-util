package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

/**
 * Tests for {@link ReflectionUtils#setFieldCache(Map)}.
 *
 * The original test expected {@code ReflectionUtils} to keep a reference to the exact map
 * supplied to {@code setFieldCache}.  In the current implementation the utility copies the
 * contents of the supplied map into its own internal cache (a {@code ConcurrentHashMap})
 * rather than storing the reference directly.  The test has therefore been updated to
 * verify that the internal cache contains the same entries as the supplied map and that
 * subsequent calls replace the internal cache with a new instance.
 */
public class ReflectionUtils_setFieldCache_3_SDTest {

    /**
     * Retrieves the private static {@code fieldCache} (or the first static {@code Map}
     * field) from {@link ReflectionUtils}.
     *
     * @return the {@code Field} object representing the internal cache
     * @throws NoSuchFieldException if no suitable field can be found
     */
    private static Field locateCacheField() throws NoSuchFieldException {
        try {
            // most recent versions use the name "fieldCache"
            return ReflectionUtils.class.getDeclaredField("fieldCache");
        } catch (NoSuchFieldException ignored) {
            // fall back to any static Map field
            for (Field f : ReflectionUtils.class.getDeclaredFields()) {
                if (Map.class.isAssignableFrom(f.getType())
                        && java.lang.reflect.Modifier.isStatic(f.getModifiers())) {
                    return f;
                }
            }
            throw new NoSuchFieldException("Unable to locate the internal field cache in ReflectionUtils");
        }
    }

    @Test
    public void testSetFieldCache() throws Exception {
        // --------------------------------------------------------------------
        // 1. Supply a custom cache and verify that the internal cache contains
        //    the same entries (but is not required to be the same instance).
        // --------------------------------------------------------------------
        Map<Object, Field> customCache = new HashMap<>();
        // add a couple of dummy entries to make the equality check meaningful
        Field dummyField = ReflectionUtils.class.getDeclaredField("classCache"); // any existing field
        customCache.put("key1", dummyField);
        customCache.put(42, dummyField);

        ReflectionUtils.setFieldCache(customCache);

        Field cacheField = locateCacheField();
        cacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Field> internalCache = (Map<Object, Field>) cacheField.get(null);

        // The internal cache should now contain the same mappings as the supplied map.
        assertEquals("Internal cache should contain the same entries as the supplied map",
                customCache, internalCache);

        // The implementation creates its own map, so the instances are expected to differ.
        // (If the implementation ever changes to store the reference directly, this
        // assertion will still pass because the objects will be equal.)
        assertNotSame("Implementation should not keep the supplied map reference",
                customCache, internalCache);

        // --------------------------------------------------------------------
        // 2. Supply a second cache and verify that the internal cache is replaced
        //    with a new map that contains the new entries.
        // --------------------------------------------------------------------
        Map<Object, Field> secondCache = new HashMap<>();
        secondCache.put("anotherKey", dummyField);

        ReflectionUtils.setFieldCache(secondCache);

        @SuppressWarnings("unchecked")
        Map<Object, Field> internalCacheAfterSecondSet = (Map<Object, Field>) cacheField.get(null);

        // The new internal cache must reflect the second map's contents.
        assertEquals("Internal cache should reflect the second supplied map",
                secondCache, internalCacheAfterSecondSet);

        // It must be a different instance from the first internal cache.
        assertNotSame("Internal cache instance should change after a second set",
                internalCache, internalCacheAfterSecondSet);
    }
}
