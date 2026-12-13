package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.assertSame;

/**
 * Tests for {@link ReflectionUtils#setFieldCache(Map)}.
 */
public class ReflectionUtils_setFieldCache_3_SBDUTest {

    @Test
    public void testSetFieldCache() throws Exception {
        // Obtain the private static field that holds the cache inside ReflectionUtils
        Field cacheHolder = ReflectionUtils.class.getDeclaredField("FIELD_NAME_CACHE");
        cacheHolder.setAccessible(true);

        // Preserve the original cache so we can restore it after the test
        @SuppressWarnings("unchecked")
        Map<Object, Field> originalCache = (Map<Object, Field>) cacheHolder.get(null);

        // Create a new cache instance
        Map<Object, Field> customCache = new ConcurrentHashMap<>();

        // Apply the custom cache via the public API
        ReflectionUtils.setFieldCache(customCache);

        // Verify that the internal cache reference has been replaced
        @SuppressWarnings("unchecked")
        Map<Object, Field> afterCache = (Map<Object, Field>) cacheHolder.get(null);
        assertSame("FIELD_NAME_CACHE should be replaced with the provided cache", customCache, afterCache);

        // Clean‑up: restore the original cache to avoid side‑effects for other tests
        ReflectionUtils.setFieldCache(originalCache);
    }
}
