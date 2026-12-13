package com.cedarsoftware.util;

import com.cedarsoftware.util.ReflectionUtils;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tests for {@link ReflectionUtils#setFieldCache(Map)}.
 */
public class ReflectionUtils_setFieldCache_3_SBDTest {

    @Test
    public void testSetFieldCache() throws Exception {
        // Arrange: create a custom cache implementation
        Map<Object, Field> customCache = new ConcurrentHashMap<>();

        // Act: set the custom cache via the public API
        ReflectionUtils.setFieldCache(customCache);

        // Assert: the private static FIELD_NAME_CACHE field now references the same instance
        Field cacheField = ReflectionUtils.class.getDeclaredField("FIELD_NAME_CACHE");
        cacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Field> actualCache = (Map<Object, Field>) cacheField.get(null);

        assertSame("ReflectionUtils should use the custom cache that was supplied", customCache, actualCache);
    }
}
