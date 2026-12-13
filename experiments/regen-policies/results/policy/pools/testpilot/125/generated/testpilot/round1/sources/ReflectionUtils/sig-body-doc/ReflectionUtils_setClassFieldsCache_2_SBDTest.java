package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.assertSame;

/**
 * Tests for {@link ReflectionUtils#setClassFieldsCache(Map)}.
 */
public class ReflectionUtils_setClassFieldsCache_2_SBDTest {

    @Test
    public void testSetClassFieldsCache() throws Exception {
        // Obtain the private static cache field from ReflectionUtils
        Field cacheField = ReflectionUtils.class.getDeclaredField("FIELDS_CACHE");
        cacheField.setAccessible(true);

        // Preserve the original cache so we can restore it after the test
        @SuppressWarnings("unchecked")
        Map<Object, Collection<Field>> originalCache = (Map<Object, Collection<Field>>) cacheField.get(null);

        try {
            // Create a custom cache implementation (simple HashMap is sufficient for the test)
            @SuppressWarnings("unchecked")
            Map<Object, Collection<Field>> customCache = new HashMap<>();

            // Set the custom cache via the public API
            ReflectionUtils.setClassFieldsCache(customCache);

            // Verify that the internal static field now references the custom cache
            @SuppressWarnings("unchecked")
            Map<Object, Collection<Field>> actualCache = (Map<Object, Collection<Field>>) cacheField.get(null);
            assertSame("The internal cache should be the same instance that was supplied",
                    customCache, actualCache);
        } finally {
            // Restore the original cache to avoid side‑effects for other tests
            ReflectionUtils.setClassFieldsCache(originalCache);
        }
    }
}
