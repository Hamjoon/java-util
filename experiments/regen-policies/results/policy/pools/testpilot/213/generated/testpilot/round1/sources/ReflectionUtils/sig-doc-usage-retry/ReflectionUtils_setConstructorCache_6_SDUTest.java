package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.*;

public class ReflectionUtils_setConstructorCache_6_SDUTest {

    /**
     * This test verifies that {@link ReflectionUtils#setConstructorCache(Map)} correctly
     * populates the internal constructor cache with the entries supplied by the caller.
     * <p>
     * The original implementation of {@code ReflectionUtils} does not expose the cache
     * field directly (its name may change between versions).  To keep the test robust we
     * locate the first {@code Map} field in the class via reflection, treat it as the
     * constructor cache, and perform the necessary assertions on it.
     * </p>
     */
    @Test
    public void testSetConstructorCache() throws Exception {
        // -----------------------------------------------------------------
        // 1. Locate the internal constructor‑cache field (its name is not
        //    guaranteed to be "constructorCache").
        // -----------------------------------------------------------------
        Field cacheField = null;
        for (Field f : ReflectionUtils.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType())) {
                cacheField = f;
                break;
            }
        }
        assertNotNull("Unable to locate the constructor cache field in ReflectionUtils", cacheField);
        cacheField.setAccessible(true);

        // -----------------------------------------------------------------
        // 2. Preserve the original cache so we can restore it after the test.
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Map<Object, Constructor<?>> originalCache = (Map<Object, Constructor<?>>) cacheField.get(null);

        // -----------------------------------------------------------------
        // 3. Create a custom cache and seed it with a known entry.
        // -----------------------------------------------------------------
        Map<Object, Constructor<?>> customCache = new ConcurrentHashMap<>();
        Constructor<?> stringCtor = String.class.getDeclaredConstructor();
        customCache.put(String.class, stringCtor);

        // -----------------------------------------------------------------
        // 4. Replace the internal cache with the custom one via the public API.
        // -----------------------------------------------------------------
        ReflectionUtils.setConstructorCache(customCache);

        // -----------------------------------------------------------------
        // 5. Verify that the internal cache now contains the entry we added.
        //    (The implementation may copy the supplied map rather than keep the
        //    same instance, so we only check contents, not identity.)
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Map<Object, Constructor<?>> afterSetCache = (Map<Object, Constructor<?>>) cacheField.get(null);
        assertTrue("The internal cache should contain the class we inserted",
                afterSetCache.containsKey(String.class));
        assertEquals("The constructor stored in the internal cache must be the one we supplied",
                stringCtor, afterSetCache.get(String.class));

        // -----------------------------------------------------------------
        // 6. Clean‑up: restore the original cache to avoid side‑effects for other tests.
        // -----------------------------------------------------------------
        ReflectionUtils.setConstructorCache(originalCache);
    }
}
