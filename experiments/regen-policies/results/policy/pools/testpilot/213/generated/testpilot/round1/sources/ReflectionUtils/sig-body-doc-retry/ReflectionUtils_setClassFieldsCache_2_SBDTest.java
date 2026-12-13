package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.*;

public class ReflectionUtils_setClassFieldsCache_2_SBDTest {

    @Test
    public void testSetClassFieldsCache() throws Exception {
        // Obtain the private static field that holds the cache (it is an AtomicReference)
        Field cacheField = ReflectionUtils.class.getDeclaredField("FIELDS_CACHE");
        cacheField.setAccessible(true);

        @SuppressWarnings("unchecked")
        AtomicReference<Map<Object, Collection<Field>>> cacheRef =
                (AtomicReference<Map<Object, Collection<Field>>>) cacheField.get(null);

        // Preserve the original cache so we can restore it after the test
        @SuppressWarnings("unchecked")
        Map<Object, Collection<Field>> originalCache = cacheRef.get();

        // Use a thread‑safe map (ConcurrentHashMap) as the custom cache
        Map<Object, Collection<Field>> customCache = new ConcurrentHashMap<>();

        try {
            // Set the custom cache via the public API
            ReflectionUtils.setClassFieldsCache(customCache);

            // Retrieve the cache again and verify it now references our custom map
            @SuppressWarnings("unchecked")
            Map<Object, Collection<Field>> afterSetCache = cacheRef.get();

            // The implementation of setClassFieldsCache calls ensureThreadSafe which
            // returns the same instance for a ConcurrentHashMap, so we can compare by identity.
            assertSame(
                    "The cache field should be replaced with the custom cache instance",
                    customCache,
                    afterSetCache
            );
        } finally {
            // Restore the original cache to avoid side effects for other tests
            cacheRef.set(originalCache);
        }
    }
}
