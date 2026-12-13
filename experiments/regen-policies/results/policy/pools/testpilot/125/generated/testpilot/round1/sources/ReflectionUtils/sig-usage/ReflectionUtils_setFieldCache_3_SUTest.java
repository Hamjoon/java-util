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
public class ReflectionUtils_setFieldCache_3_SUTest {

    @Test
    public void testSetFieldCache() throws Exception {
        // Arrange: create a custom cache instance
        Map<Object, Field> customCache = new ConcurrentHashMap<>();

        // Act: set the custom cache on ReflectionUtils
        ReflectionUtils.setFieldCache(customCache);

        // Assert: the private static fieldCache inside ReflectionUtils now points to our map
        Field cacheField = ReflectionUtils.class.getDeclaredField("fieldCache");
        cacheField.setAccessible(true);
        Object internalCache = cacheField.get(null);
        assertSame("ReflectionUtils should use the cache instance supplied via setFieldCache",
                customCache, internalCache);

        // Additional sanity check: modifications to the map are reflected through the internal reference
        Field dummyField = String.class.getDeclaredField("value");
        customCache.put(String.class, dummyField);
        @SuppressWarnings("unchecked")
        Map<Object, Field> retrievedCache = (Map<Object, Field>) cacheField.get(null);
        assertTrue("The internal cache should contain the entry we just added", retrievedCache.containsKey(String.class));
        assertEquals("The stored field must be the same as the one we put", dummyField, retrievedCache.get(String.class));
    }
}
