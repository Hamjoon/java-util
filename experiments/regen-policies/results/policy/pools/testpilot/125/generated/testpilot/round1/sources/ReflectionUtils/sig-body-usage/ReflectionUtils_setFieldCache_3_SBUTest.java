package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tests the {@code ReflectionUtils#setFieldCache(Map<Object, Field>)} method.
 * The test verifies that the internal static cache reference is replaced by the
 * supplied map and that subsequent modifications to the supplied map are reflected
 * in the internal cache.
 */
public class ReflectionUtils_setFieldCache_3_SBUTest {

    @Test
    public void testSetFieldCache() throws Exception {
        // Arrange: create a custom cache instance
        Map<Object, Field> customCache = new ConcurrentHashMap<>();

        // Act: set the custom cache via the public API
        ReflectionUtils.setFieldCache(customCache);

        // Assert: the private static FIELD_NAME_CACHE now points to the same instance
        Field cacheField = ReflectionUtils.class.getDeclaredField("FIELD_NAME_CACHE");
        cacheField.setAccessible(true);
        Object internalCache = cacheField.get(null);
        assertSame("FIELD_NAME_CACHE should reference the map supplied to setFieldCache",
                customCache, internalCache);

        // Additional check: modifications to the supplied map are visible through the internal cache
        Field stringValueField = String.class.getDeclaredField("value");
        customCache.put("testKey", stringValueField);
        Object retrieved = ((Map<?, ?>) internalCache).get("testKey");
        assertSame("Field retrieved from internal cache must be the same instance that was put into the custom map",
                stringValueField, retrieved);
    }
}
