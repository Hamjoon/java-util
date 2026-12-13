package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.*;

public class ReflectionUtils_setSortedConstructorsCache_7_SBDTest {

    @Test
    public void testSetSortedConstructorsCache() throws Exception {
        // Prepare a thread‑safe map that will be used as the custom cache.
        Map<Object, Constructor<?>[]> customCache = new ConcurrentHashMap<>();

        // Obtain the AtomicReference that actually holds the cache.
        Field cacheField = ReflectionUtils.class.getDeclaredField("SORTED_CONSTRUCTORS_CACHE");
        cacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        AtomicReference<Map<Object, Constructor<?>[]>> cacheRef =
                (AtomicReference<Map<Object, Constructor<?>[]>>) cacheField.get(null);

        // Preserve the original cache so we can restore it after the test.
        Map<Object, Constructor<?>[]> originalCache = cacheRef.get();

        try {
            // Invoke the method under test.
            ReflectionUtils.setSortedConstructorsCache(customCache);

            // Verify that the AtomicReference now holds the map we supplied.
            Map<Object, Constructor<?>[]> afterCache = cacheRef.get();
            assertSame("The sorted constructors cache should be replaced by the supplied map",
                    customCache, afterCache);
        } finally {
            // Restore the original cache to avoid side‑effects for other tests.
            cacheRef.set(originalCache);
        }
    }
}
