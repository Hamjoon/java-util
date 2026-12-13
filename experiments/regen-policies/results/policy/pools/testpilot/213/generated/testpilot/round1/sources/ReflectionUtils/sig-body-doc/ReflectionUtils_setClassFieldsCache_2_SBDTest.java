package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.*;

public class ReflectionUtils_setClassFieldsCache_2_SBDTest {

    @Test
    public void testSetClassFieldsCache() throws Exception {
        // Obtain the private static field that holds the cache
        Field cacheField = ReflectionUtils.class.getDeclaredField("FIELDS_CACHE");
        cacheField.setAccessible(true);

        // Preserve the original cache so we can restore it after the test
        @SuppressWarnings("unchecked")
        Map<Object, Collection<java.lang.reflect.Field>> originalCache =
                (Map<Object, Collection<java.lang.reflect.Field>>) cacheField.get(null);

        // Use a thread‑safe map (ConcurrentHashMap) as the custom cache
        Map<Object, Collection<java.lang.reflect.Field>> customCache = new ConcurrentHashMap<>();

        try {
            // Set the custom cache via the public API
            ReflectionUtils.setClassFieldsCache(customCache);

            // Retrieve the cache field again and verify it now references our custom map
            @SuppressWarnings("unchecked")
            Map<Object, Collection<java.lang.reflect.Field>> afterSetCache =
                    (Map<Object, Collection<java.lang.reflect.Field>>) cacheField.get(null);

            // The implementation of setClassFieldsCache calls ensureThreadSafe which
            // returns the same instance for a ConcurrentHashMap, so we can compare by identity.
            assertSame("The cache field should be replaced with the custom cache instance",
                    customCache, afterSetCache);
        } finally {
            // Restore the original cache to avoid side effects for other tests
            cacheField.set(null, originalCache);
        }
    }
}
